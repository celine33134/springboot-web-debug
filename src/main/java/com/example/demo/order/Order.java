// src/main/java/com/example/demo/order/Order.java
package com.example.demo.order;

import jakarta.persistence.*;
        import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderNumber;
    private BigDecimal amount;
    private String status; // CREATED, PAID, SHIPPED, COMPLETED
    private LocalDateTime createTime;
}

