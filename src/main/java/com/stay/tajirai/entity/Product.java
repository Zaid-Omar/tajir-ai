package com.stay.tajirai.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private String name;

    private String description;
    private String color;
    private String size;

    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private Integer stock;


}
