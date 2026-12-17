package com.nexora.crm.model;

import java.util.Collections;
import java.util.List;

/**
 * Generic pagination container for table listings.
 */
public class PagedResult<T> {

    private final List<T> items;
    private final int page;
    private final int pageSize;
    private final int totalItems;

    public PagedResult(List<T> items, int page, int pageSize, int totalItems) {
        this.items = items == null ? Collections.emptyList() : items;
        this.pageSize = Math.max(1, pageSize);
        this.totalItems = Math.max(0, totalItems);
        int maxPage = Math.max(1, getTotalPages());
        this.page = Math.max(1, Math.min(page, maxPage));
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getTotalPages() {
        if (totalItems == 0) {
            return 1;
        }
        return (int) Math.ceil((double) totalItems / pageSize);
    }

    public boolean isHasPrevious() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < getTotalPages();
    }

    public int getStartItem() {
        if (totalItems == 0) {
            return 0;
        }
        return (page - 1) * pageSize + 1;
    }

    public int getEndItem() {
        if (totalItems == 0) {
            return 0;
        }
        return Math.min(totalItems, (page - 1) * pageSize + items.size());
    }
}
