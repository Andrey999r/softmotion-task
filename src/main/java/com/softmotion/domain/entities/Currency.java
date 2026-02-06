package com.softmotion.domain.entities;

import lombok.Getter;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

@Getter
public class Currency implements Iterable<String> {

    private static final List<String> FIELD_NAMES =
            Arrays.stream(Currency.class.getDeclaredFields())
                    .filter(f -> !Modifier.isStatic(f.getModifiers()))
                    .map(Field::getName)
                    .map(name -> "@" + name)
                    .toList();
    private String id;
    private String rate;

    @Override
    public Iterator<String> iterator() {
        return FIELD_NAMES.iterator();
    }
}
