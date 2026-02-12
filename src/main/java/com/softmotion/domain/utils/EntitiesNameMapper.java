package com.softmotion.domain.utils;

import com.softmotion.domain.entities.Category;
import com.softmotion.domain.entities.Currency;
import com.softmotion.domain.entities.Offer;
import com.softmotion.domain.entities.Shop;
import com.softmotion.exceptions.ExceptionModel;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class EntitiesNameMapper {
    private static final Map<String, Class<?>> mapOfEntities = new HashMap<>();

    static {
        mapOfEntities.put("offer", Offer.class);
        mapOfEntities.put("shop", Shop.class);
        mapOfEntities.put("currency", Currency.class);
        mapOfEntities.put("category", Category.class);
    }

    public static Class<?> getClassOfEntity(String tableName) {
        if (mapOfEntities.containsKey(tableName))
            return mapOfEntities.get(tableName);
        ExceptionModel exceptionModel = ExceptionModel.builder()
                .shortMessage("Нет таблицы " + tableName + " в папке entities")
                .timeOfException(Instant.now())
                .build();
        throw new IllegalArgumentException(exceptionModel.toString());
    }
    public static Class<?> getEntityFieldType(Class<?> entityTable, String field) {
        try {
            return entityTable.getDeclaredField(field).getType();
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }
    public static String toManyName(String tableName) {
        return switch (tableName) {
            case "currency" -> "currencies";
            case "category" -> "categories";
            case "offer" -> "offers";
            default -> tableName;
        };
    }

    public static String toOneName(String tableName) {
        return switch (tableName) {
            case "currencies" -> "currency";
            case "categories" -> "category";
            case "offers" -> "offer";
            default -> tableName;
        };
    }
}
