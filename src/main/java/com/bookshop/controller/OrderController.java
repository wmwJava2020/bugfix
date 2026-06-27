package com.bookshop.controller;

import com.bookshop.model.Order;
import com.bookshop.model.OrderItem;
import com.bookshop.service.BookService;
import com.bookshop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private BookService bookService;

    @PostMapping("/order")
    public String placeOrder(@RequestParam String customerName,
                              @RequestParam(required = false) List<Long> bookId,
                              @RequestParam(required = false) List<Integer> quantity,
                              Model model) {

        List<OrderItem> items = new ArrayList<>();
        if (bookId != null && quantity != null) {
            for (int i = 0; i < bookId.size(); i++) {
                int qty = quantity.get(i);
                if (qty > 0) {
                    items.add(new OrderItem(bookId.get(i), null, qty));
                }
            }
        }

        if (items.isEmpty()) {
            model.addAttribute("books", bookService.getAllBooks());
            model.addAttribute("error", "Please choose at least one book with a quantity greater than zero.");
            return "menu";
        }

        Order order = orderService.placeOrder(customerName, items);
        model.addAttribute("order", order);
        return "order-confirmation";
    }

    @GetMapping("/orders")
    public String orderHistory(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "orders-history";
    }
}
