package com.softmotion.domain.entities;

import lombok.Getter;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

@Getter
public class Offer implements Iterable<String> {

    private Long id;
    private Boolean available;
    private String url;
    private Long price;
    private String currencyId;
    private Long categoryId;
    private String picture;
    private String name;
    private String vendor;
    private String vendorCode;
    private String description;
    private java.util.Map<String, String> param;
    private Integer count;

    private static final List<String> FIELD_NAMES =
            Arrays.stream(Offer.class.getDeclaredFields())
                    .filter(f -> !Modifier.isStatic(f.getModifiers()))
                    .map(Field::getName)
                    .filter(name -> !name.equals("id") && !name.equals("available"))
                    .toList();

    @Override
    public Iterator<String> iterator() {
        return FIELD_NAMES.iterator();
    }
}