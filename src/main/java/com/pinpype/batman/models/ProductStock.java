package com.pinpype.batman.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonFormat;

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
public class ProductStock {
    private Long id;
    private BigDecimal price;
    private Integer quantity;
    private Long productId;
    private Long shopId;
    private Long sizeId;
    private String description;
    private Boolean isDeleted;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private Product product = new Product();
    private Shop shop = new Shop();
    private Size size = new Size();
    private Currency currency = new Currency(); 
    private Set<OrderDetail> orderDetails = new HashSet<>();
}