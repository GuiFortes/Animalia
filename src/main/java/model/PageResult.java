package model;

import java.util.List;

public class PageResult<T> {

    private final List<T> items;

    private final int page;
    private final int pageSize;

    private final long totalItems;

    public PageResult(
            List<T> items,
            int page,
            int pageSize,
            long totalItems) {

        this.items = List.copyOf(items);
        this.page = page;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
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

    public long getTotalItems() {
        return totalItems;
    }

    public long getTotalPages() {

        return (long) Math.ceil(
                (double) totalItems / pageSize
        );
    }

    public boolean hasNext() {
        return page < getTotalPages();
    }

    public boolean hasPrevious() {
        return page > 1;
    }
}