package com.bookshop.service;

import com.bookshop.model.Book;
import com.bookshop.model.Order;
import com.bookshop.model.OrderItem;
import com.bookshop.repository.BookRepository;
import com.bookshop.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Handles placing orders: pricing each line item, applying the shop's
 * loyalty discount, and persisting the result.
 *
 * Loyalty rule: any single order containing 5 or more books (combined
 * across all line items) gets 10% off the subtotal.
 */
@Service
public class OrderService {

    private static final BigDecimal LOYALTY_DISCOUNT_RATE = new BigDecimal("0.10");
    private static final int LOYALTY_MIN_QUANTITY = 5;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private OrderRepository orderRepository;

    // Subtotal is declared outside the method, it belongs to the OrderService object, not to any one call of placeOrder().
    // Every call to placeOrder() reads and writes the same piece of memory
    // test result before bug fix : Expected :32.50 but Actual   :65.00

     //private BigDecimal subtotal = BigDecimal.ZERO;

    public Order placeOrder(String customerName, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An order must contain at least one item.");
        }

        // Moving inside to the method,
        // when local variable is created fresh on the stack every time the method is invoked and disappears when the method returns.
        BigDecimal subtotal = BigDecimal.ZERO;

        int totalQuantity = 0;

        for (OrderItem item : items) {
            Book book = bookRepository.findById(item.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("Unknown book id: " + item.getBookId()));



            item.setBookTitle(book.getTitle());

            BigDecimal lineTotal = book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(lineTotal);
            totalQuantity += item.getQuantity();
        }

        BigDecimal total = applyLoyaltyDiscount(subtotal, totalQuantity);

        Order order = new Order();
        order.setCustomerName(customerName);
        order.setItems(items);
        order.setTotal(total);
        order.setPlacedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    private BigDecimal applyLoyaltyDiscount(BigDecimal amount, int quantity) {
        if (quantity >= LOYALTY_MIN_QUANTITY) {
            BigDecimal discount = amount.multiply(LOYALTY_DISCOUNT_RATE);
            return amount.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
