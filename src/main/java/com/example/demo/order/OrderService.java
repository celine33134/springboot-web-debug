// src/main/java/com/example/demo/order/OrderService.java
package com.example.demo.order;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.time.LocalDateTime;

@Service
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    // 模拟一个固定线程池 - 后续会引发问题
    private final ExecutorService asyncExecutor = Executors.newFixedThreadPool(2);

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrder(String orderNumber, BigDecimal amount) {
        Order order = new Order();
        order.setOrderNumber(orderNumber);
        order.setAmount(amount);
        order.setStatus("CREATED");
        order.setCreateTime(LocalDateTime.now());
        // 模拟复杂业务逻辑，潜在空指针或计算错误
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("订单金额必须大于0");
        }
        Order savedOrder = orderRepository.save(order);
        log.info("订单创建成功: {}", savedOrder.getId());

        // 触发异步操作，模拟通知或风控
        triggerAsyncProcessing(savedOrder.getId());
        return savedOrder;
    }

    private void triggerAsyncProcessing(Long orderId) {
        CompletableFuture.runAsync(() -> {
            try {
                // 模拟耗时操作
                Thread.sleep(1000);
                log.info("异步处理完成 for order: {}", orderId);
                // 假设这里有复杂的业务逻辑，可能出错
                if (orderId % 3 == 0) { // 模拟特定条件失败
                    throw new RuntimeException("模拟异步处理失败");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("异步处理被中断", e);
            } catch (Exception e) {
                log.error("异步处理发生异常", e); // 异常被吞没，主流程不知道
            }
        }, asyncExecutor);
    }

    // 一个模拟性能问题的方法
    public BigDecimal calculateTotal(List<Order> orders) {
        return orders.stream()
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add); // 看似简单，但orders很大时...
    }

    // 供后续异步链调试用
    public CompletableFuture<String> processOrderAsync(Long orderId) {
        return CompletableFuture.supplyAsync(() -> {
                    log.info("阶段1: 查询订单 {}", orderId);
                    return orderRepository.findById(orderId).orElseThrow();
                }, asyncExecutor)
                .thenApplyAsync(order -> {
                    log.info("阶段2: 计算税费 {}", order.getId());
                    if (order.getAmount().intValue() > 1000) {
                        throw new IllegalArgumentException("金额过大，需人工审核");
                    }
                    return order.getAmount().multiply(new BigDecimal("0.13"));
                }, asyncExecutor)
                .thenApplyAsync(tax -> {
                    log.info("阶段3: 格式化结果");
                    return "税金为: " + tax.setScale(2);
                }, asyncExecutor)
                .exceptionally(ex -> {
                    log.error("异步处理链失败", ex);
                    return "处理失败: " + ex.getMessage();
                });
    }

    // 死锁模拟方法（后面用）
    public void simulateDeadlock() {
        Object lockA = new Object();
        Object lockB = new Object();

        new Thread(() -> {
            synchronized (lockA) {
                log.info("Thread-1 持有 lockA");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
                synchronized (lockB) {
                    log.info("Thread-1 获得 lockB");
                }
            }
        }).start();

        new Thread(() -> {
            synchronized (lockB) {
                log.info("Thread-2 持有 lockB");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
                synchronized (lockA) {
                    log.info("Thread-2 获得 lockA");
                }
            }
        }).start();
    }
}
