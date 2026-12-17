package com.nexora.crm.service;

import com.nexora.crm.dao.AppSettingsDAO;
import com.nexora.crm.model.Customer;
import com.nexora.crm.util.PasswordUtil;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class CustomerPortalServiceImplTest {

    private CustomerServiceImplTest.InMemoryCustomerDAO dao;
    private CustomerPortalService portalService;

    @Before
    public void setUp() {
        dao = new CustomerServiceImplTest.InMemoryCustomerDAO();
        AppSettingsDAO settingsDAO = new AppSettingsDAO() {
            @Override
            public Map<String, String> findAll() {
                return Collections.singletonMap("allow_customer_registration", "true");
            }

            @Override
            public String getSetting(String key, String defaultValue) {
                return "true";
            }

            @Override
            public void saveAll(Map<String, String> settings) {
            }
        };
        portalService = new CustomerPortalServiceImpl(dao, null, settingsDAO);
    }

    @Test
    public void registersLogsInEditsProfileAndChangesPassword() throws ServiceException {
        Customer reg = new Customer();
        reg.setFullName("Ananya Iyer");
        reg.setEmail("ananya@iyerlabs.in");
        reg.setMobile("+91 98201 55500");
        reg.setCompany("Iyer Labs");
        reg.setAddress("120 Indiranagar, Bengaluru");

        Customer created = portalService.register(reg, "Customer@123", "Customer@123");
        assertEquals("NX-1001", created.getCustomerCode());
        assertTrue(created.isActiveStatus());
        assertTrue(created.isPortalEnabled());

        Customer loggedIn = portalService.login("ananya@iyerlabs.in", "Customer@123");
        assertEquals(created.getId(), loggedIn.getId());

        Customer updated = portalService.updateOwnProfile(
                created.getId(), "Ananya S. Iyer", "ananya@iyerlabs.in",
                "+91 98201 55500", "Iyer Labs Pvt Ltd", "122 Indiranagar, Bengaluru");
        assertEquals("Ananya S. Iyer", updated.getFullName());

        portalService.changeOwnPassword(created.getId(), "Customer@123", "BetterPass@99", "BetterPass@99");
        assertTrue(PasswordUtil.verifyPassword("BetterPass@99", dao.findById(created.getId()).orElseThrow().getPasswordHash()));
    }

    @Test
    public void blocksInactiveCustomerLogin() throws ServiceException {
        Customer reg = new Customer();
        reg.setFullName("Inactive User");
        reg.setEmail("inactive@example.com");
        reg.setMobile("+91 98100 11111");
        reg.setAddress("50 Connaught Place, Delhi");

        Customer created = portalService.register(reg, "Customer@123", "Customer@123");
        dao.updateStatus(created.getId(), Customer.STATUS_INACTIVE);

        try {
            portalService.login("inactive@example.com", "Customer@123");
            fail("Expected INACTIVE customer login to be rejected");
        } catch (ServiceException e) {
            assertTrue(e.getMessage().contains("INACTIVE"));
        }
    }
}
