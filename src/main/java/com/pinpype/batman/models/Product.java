package com.pinpype.batman.models;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.checkerframework.checker.units.qual.C;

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
public class Product {
    private Long id;
    private String name;
    private String originalMainImageFileName;
    private String mainImagePath;
    private Long categoryId;
    private Long typeId;
    private Long brandId;
    private String description;
    private Boolean isDeleted;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private Set<User> users = new HashSet<>();
    private Category category = new Category();
    private Brand brand = new Brand();
    private Type type = new Type(); 
    private Set<Shop> shops = new HashSet<>();
}
