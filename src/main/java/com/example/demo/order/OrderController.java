// src/main/java/com/example/demo/order/OrderController.java
package com.example.demo.order;

import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Order createOrder(@RequestParam String number, @RequestParam BigDecimal amount) {
        return orderService.createOrder(number, amount);
    }

    // 供测试异步链用
    @GetMapping("/async/{id}")
    public CompletableFuture<String> processAsync(@PathVariable Long id) {
        return orderService.processOrderAsync(id);
    }

    // 供测试死锁用
    @GetMapping("/deadlock")
    public String deadlock() {
        orderService.simulateDeadlock();
        return "死锁模拟已触发";
    }
}

