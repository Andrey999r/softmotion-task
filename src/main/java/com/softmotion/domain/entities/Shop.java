package com.softmotion.domain.entities;

import lombok.Getter;

import java.util.List;

@Getter
public class Shop {
    private String name;
    private String company;
    private String url;
    private String platform;
    private String version;
    private Boolean enableAutoDiscounts;
    private List<Currency> currencies;
    private List<Category> categories;
    private List<Offer> offers;
}