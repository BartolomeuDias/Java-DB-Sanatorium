// dto/PaginationResult.java
package dto;

import java.util.List;

public class PaginationResult<T> {
    private List<T> items;
    private int totalItems;
    private int currentPage;
    private int pageSize;
    private int totalPages;

    public PaginationResult(List<T> items, int totalItems, int currentPage, int pageSize) {
        this.items = items;
        this.totalItems = totalItems;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalPages = (int) Math.ceil((double) totalItems / pageSize);
    }

    // геттеры
    public List<T> getItems() { return items; }
    public int getTotalItems() { return totalItems; }
    public int getCurrentPage() { return currentPage; }
    public int getPageSize() { return pageSize; }
    public int getTotalPages() { return totalPages; }

    public boolean isHasPrevious() { return currentPage > 1; }
    public boolean isHasNext() { return currentPage < totalPages; }
}
