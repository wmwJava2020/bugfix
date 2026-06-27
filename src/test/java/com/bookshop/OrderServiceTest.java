package com.bookshop;

import com.bookshop.model.Book;
import com.bookshop.model.Order;
import com.bookshop.model.OrderItem;
import com.bookshop.repository.BookRepository;
import com.bookshop.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void eachOrderTotalIsPricedIndependently() {
        Book book = bookRepository.findAll().get(0); // "The Pragmatic Programmer", $32.50

        Order first = orderService.placeOrder("Alice", List.of(new OrderItem(book.getId(), null, 1)));
        assertEquals(book.getPrice().setScale(2), first.getTotal(),
                "First order total should just be the price of one book");

        Order second = orderService.placeOrder("Bob", List.of(new OrderItem(book.getId(), null, 1)));
        assertEquals(book.getPrice().setScale(2), second.getTotal(),
                "Bob's order should cost the same as Alice's - one order should never affect another's total");
    }

    @Test
    void loyaltyDiscountAppliesAtFiveOrMoreBooks() {
        Book book = bookRepository.findAll().get(0); // "The Pragmatic Programmer", $32.50

        Order order = orderService.placeOrder("Charlie", List.of(new OrderItem(book.getId(), null, 5)));

        BigDecimal expected = book.getPrice()
                .multiply(BigDecimal.valueOf(5))
                .multiply(new BigDecimal("0.9"))
                .setScale(2, RoundingMode.HALF_UP);

        assertEquals(expected, order.getTotal(),
                "5 books should be 10% off the 5x subtotal, nothing more, nothing less");
    }
}
