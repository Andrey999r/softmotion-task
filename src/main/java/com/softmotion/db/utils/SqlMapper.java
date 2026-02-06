package com.softmotion.db.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.softmotion.exceptions.ExceptionModel;
import org.postgresql.util.PGobject;

import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public class SqlMapper {
    public static String toSqlType(Class<?> javaType) {
        if (javaType == String.class) return "TEXT";
        if (javaType == Integer.class || javaType == int.class) return "INTEGER";
        if (javaType == Long.class || javaType == long.class) return "BIGINT";
        if (javaType == Boolean.class || javaType == boolean.class) return "BOOLEAN";
        if (javaType == Double.class || javaType == double.class) return "DOUBLE PRECISION";
        if (javaType == LocalDate.class) return "DATE";
        if (javaType == LocalDateTime.class || javaType == Instant.class) return "TIMESTAMP";
        if (javaType == Map.class) return "JSONB";
        ExceptionModel message = ExceptionModel.builder()
                .shortMessage("Нет типа " + javaType.getName() + " в маппере")
                .timeOfException(Instant.now())
                .build();
        throw new IllegalArgumentException(message.toString());
    }
}
