package com.softmotion.domain.entities;

import lombok.Getter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

@Getter
public class Category implements Iterable<String> {

    private Long id;
    private Long parentId;
    private String name;

    private static final List<String> FIELD_NAMES =
            Arrays.stream(Category.class.getDeclaredFields())
                    .filter(f -> !Modifier.isStatic(f.getModifiers()))
                    .map(Field::getName)
                    .filter(name -> !name.equals("FIELD_NAMES"))
                    .map(name -> {
                        // Для id и parentId добавляем @, для name - оставляем как есть
                        if (name.equals("id") || name.equals("parentId")) {
                            return "@" + name;
                        }
                        return name;
                    })
                    .toList();

    @Override
    public Iterator<String> iterator() {
        return FIELD_NAMES.iterator();
    }
}