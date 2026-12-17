package com.nexora.crm.service;

import com.nexora.crm.dao.CustomerDAO;
import com.nexora.crm.model.CsvImportPreview;
import com.nexora.crm.model.Customer;
import com.nexora.crm.model.CustomerFilter;
import com.nexora.crm.model.DashboardStats;
import com.nexora.crm.model.GrowthPoint;
import com.nexora.crm.model.PagedResult;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class CustomerServiceImplTest {

    private CustomerService customerService;

    @Before
    public void setUp() {
        customerService = new CustomerServiceImpl(new InMemoryCustomerDAO());
    }

    @Test
    public void createsUpdatesPaginatesTogglesAndDeletesCustomer() throws ServiceException {
        Customer c = new Customer();
        c.setFullName("Rohan Kapoor");
        c.setEmail("Rohan.Kapoor@Example.com");
        c.setMobile("+91 98111 22334");
        c.setAddress("21 MG Road, Pune");
        c.setCompany("Kapoor Digital");
        c.setStatus("ACTIVE");

        Customer created = customerService.createCustomer(c);
        assertEquals("NX-1001", created.getCustomerCode());
        assertEquals("rohan.kapoor@example.com", created.getEmail());
        assertTrue(created.isActiveStatus());

        PagedResult<Customer> page = customerService.getPagedCustomers(new CustomerFilter(), 1, 5);
        assertEquals(1, page.getTotalItems());
        assertEquals(1, page.getTotalPages());

        created.setFullName("Rohan S. Kapoor");
        Customer updated = customerService.updateCustomer(created);
        assertEquals("Rohan S. Kapoor", updated.getFullName());

        assertTrue(customerService.toggleCustomerStatus(created.getId(), "INACTIVE"));
        Customer reloaded = customerService.getCustomerById(created.getId()).orElseThrow();
        assertFalse(reloaded.isActiveStatus());

        DashboardStats stats = customerService.getDashboardStats();
        assertEquals(1, stats.getTotalCustomers());
        assertEquals(0, stats.getActiveCustomers());
        assertEquals(1, stats.getInactiveCustomers());

        assertTrue(customerService.deleteCustomer(created.getId()));
        assertTrue(customerService.getCustomerById(created.getId()).isEmpty());
    }

    @Test
    public void supportsBulkStatusUpdateAndCsvImportValidation() throws ServiceException {
        String csv = "Full Name,Email,Mobile,Company,Address,Segment,Status\n"
                + "Meera Krishnan,meera@aurora.io,+91 98400 12345,Aurora Inc,\"44 Nungambakkam High Rd, Chennai\",ENTERPRISE,ACTIVE\n"
                + "Bad User,bad-email,123,Tiny,ab,STANDARD,ACTIVE\n"
                + "Dup User,meera@aurora.io,+91 98400 12345,Dup Co,\"12 Park Street, Kolkata\",SMB,ACTIVE\n";

        CsvImportPreview preview = customerService.previewCsvImport(csv);
        assertEquals(3, preview.getTotalRows());
        assertEquals(1, preview.getValidCount());
        assertEquals(2, preview.getErrorCount());

        int imported = customerService.commitCsvImport(csv, null);
        assertEquals(1, imported);

        List<Customer> all = customerService.getCustomers(new CustomerFilter());
        assertEquals(1, all.size());
        int id = all.get(0).getId();

        int bulkUpdated = customerService.bulkUpdateStatus(Collections.singletonList(id), Customer.STATUS_INACTIVE, null);
        assertEquals(1, bulkUpdated);
        assertFalse(customerService.getCustomerById(id).orElseThrow().isActiveStatus());
    }

    @Test
    public void rejectsInvalidFieldsDuplicateEmailAndDuplicateMobile() throws ServiceException {
        Customer first = new Customer();
        first.setFullName("Elena Rostova");
        first.setEmail("elena@nordic.se");
        first.setMobile("+46 70 412 8890");
        first.setAddress("Sveavagen 44, Stockholm");
        customerService.createCustomer(first);

        Customer duplicate = new Customer();
        duplicate.setFullName("A");
        duplicate.setEmail("elena@nordic.se");
        duplicate.setMobile("+46-70-412-8890");
        duplicate.setAddress("abc");

        try {
            customerService.createCustomer(duplicate);
            fail("Expected ServiceException for validation errors");
        } catch (ServiceException e) {
            assertTrue(e.getFieldErrors().containsKey("fullName"));
            assertTrue(e.getFieldErrors().containsKey("email"));
            assertTrue(e.getFieldErrors().containsKey("mobile"));
            assertTrue(e.getFieldErrors().containsKey("address"));
        }
    }

    static class InMemoryCustomerDAO implements CustomerDAO {
        final Map<Integer, Customer> store = new LinkedHashMap<>();
        private int seq = 1;

        @Override
        public List<Customer> findAll(CustomerFilter filter) {
            return new ArrayList<>(store.values());
        }

        @Override
        public List<Customer> findPaged(CustomerFilter filter, int offset, int limit) {
            List<Customer> all = new ArrayList<>(store.values());
            int end = Math.min(all.size(), offset + limit);
            return offset >= all.size() ? Collections.emptyList() : all.subList(offset, end);
        }

        @Override
        public int countFiltered(CustomerFilter filter) {
            return store.size();
        }

        @Override
        public List<Customer> findRecent(int limit) {
            return new ArrayList<>(store.values());
        }

        @Override
        public Optional<Customer> findById(int id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public Optional<Customer> findByEmail(String email) {
            return store.values().stream()
                    .filter(c -> c.getEmail().equalsIgnoreCase(email))
                    .findFirst();
        }

        @Override
        public boolean existsByEmail(String email, Integer excludeCustomerId) {
            return store.values().stream().anyMatch(c ->
                    c.getEmail().equalsIgnoreCase(email)
                            && (excludeCustomerId == null || c.getId() != excludeCustomerId));
        }

        @Override
        public boolean existsByMobile(String mobile, Integer excludeCustomerId) {
            String digits = mobile == null ? "" : mobile.replaceAll("[^0-9]", "");
            return !digits.isEmpty() && store.values().stream().anyMatch(c ->
                    c.getMobile().replaceAll("[^0-9]", "").equals(digits)
                            && (excludeCustomerId == null || c.getId() != excludeCustomerId));
        }

        @Override
        public int countAll() {
            return store.size();
        }

        @Override
        public int countByStatus(String status) {
            return (int) store.values().stream().filter(c -> status.equalsIgnoreCase(c.getStatus())).count();
        }

        @Override
        public int countPortalEnabled() {
            return (int) store.values().stream().filter(Customer::isPortalEnabled).count();
        }

        @Override
        public int countCreatedWithinDays(int days) {
            return store.size();
        }

        @Override
        public int countCreatedBetweenDays(int olderDaysAgo, int newerDaysAgo) {
            return 0;
        }

        @Override
        public Map<String, Integer> countBySegment() {
            Map<String, Integer> counts = new LinkedHashMap<>();
            counts.put(Customer.SEGMENT_STANDARD, 0);
            counts.put(Customer.SEGMENT_SMB, 0);
            counts.put(Customer.SEGMENT_ENTERPRISE, 0);
            counts.put(Customer.SEGMENT_VIP, 0);
            for (Customer c : store.values()) {
                counts.merge(c.getSegment(), 1, Integer::sum);
            }
            return counts;
        }

        @Override
        public List<GrowthPoint> getDailyGrowth(int days) {
            return Collections.singletonList(new GrowthPoint("Today", store.size()));
        }

        @Override
        public int getNextCodeSequence() {
            return 1000 + seq;
        }

        @Override
        public Customer insert(Customer customer) {
            customer.setId(seq++);
            customer.setCreatedAt(LocalDateTime.now());
            customer.setUpdatedAt(LocalDateTime.now());
            store.put(customer.getId(), customer);
            return customer;
        }

        @Override
        public boolean update(Customer customer) {
            Customer existing = store.get(customer.getId());
            if (existing == null) {
                return false;
            }
            customer.setCreatedAt(existing.getCreatedAt());
            customer.setUpdatedAt(LocalDateTime.now());
            store.put(customer.getId(), customer);
            return true;
        }

        @Override
        public boolean updateStatus(int id, String status) {
            Customer existing = store.get(id);
            if (existing == null) {
                return false;
            }
            existing.setStatus(status);
            return true;
        }

        @Override
        public int bulkUpdateStatus(List<Integer> ids, String status) {
            int count = 0;
            for (Integer id : ids) {
                if (updateStatus(id, status)) {
                    count++;
                }
            }
            return count;
        }

        @Override
        public boolean updatePasswordHash(int id, String passwordHash) {
            Customer existing = store.get(id);
            if (existing == null) {
                return false;
            }
            existing.setPasswordHash(passwordHash);
            return true;
        }

        @Override
        public void updateLastLogin(int id) {
            Customer existing = store.get(id);
            if (existing != null) {
                existing.setLastLoginAt(LocalDateTime.now());
            }
        }

        @Override
        public boolean delete(int id) {
            return store.remove(id) != null;
        }
    }
}
