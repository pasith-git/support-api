package com.pinpype.batman.models;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class OrderDetail {
    private Long orderId;
    private Long productStockId;
    private Integer quantity;
    private Integer latestStock;
    private BigDecimal price;
    private Order order = new Order();
}
