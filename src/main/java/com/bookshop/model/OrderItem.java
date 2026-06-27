package com.bookshop.model;

/**
 * A line item within an {@link Order}: a chosen book and how many of it.
 */
public class OrderItem {

    private Long bookId;
    private String bookTitle;
    private int quantity;

    public OrderItem() {
    }

    public OrderItem(Long bookId, String bookTitle, int quantity) {
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.quantity = quantity;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
