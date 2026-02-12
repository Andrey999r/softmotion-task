package com.softmotion.xml.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import groovy.xml.slurpersupport.GPathResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DdlCreator {

    /*
     * =========================
     * CURRENCY
     * =========================
     */
    public static List<String> getCurrencyInsertDdls(GPathResult currency) {

        List<Map<String, Object>> allCurrencies =
                ValueExtractor.getAllCurrencyValues(currency);

        return buildInsertStatements("currencies", allCurrencies);
    }


    /*
     * =========================
     * CATEGORY
     * =========================
     */
    public static List<String> getCategoryInsertDdls(GPathResult category) {

        List<Map<String, Object>> allCategories =
                ValueExtractor.getAllCategoryValues(category);

        return buildInsertStatements("categories", allCategories);
    }


    /*
     * =========================
     * OFFER (сложнее из-за json param)
     * =========================
     */
    public static List<String> getOfferInsertDdls(GPathResult offer) {

        List<Map<String, Object>> allOffers =
                ValueExtractor.getAllOfferValues(offer);

        ObjectMapper mapper = new ObjectMapper();

        List<String> statements = new ArrayList<>();

        for (Map<String, Object> offerData : allOffers) {

            StringBuilder sql = new StringBuilder("INSERT INTO offers (");

            List<String> columns = new ArrayList<>();
            List<String> values = new ArrayList<>();

            for (Map.Entry<String, Object> entry : offerData.entrySet()) {

                String column = entry.getKey();
                Object value = entry.getValue();

                columns.add(column);

                if (value == null) {
                    values.add("NULL");
                }

                // JSON param
                else if (column.equals("param") && value instanceof List) {
                    try {
                        String json = mapper.writeValueAsString(value);
                        json = json.replace("'", "''");
                        values.add("'" + json + "'::jsonb");
                    } catch (Exception e) {
                        values.add("NULL");
                    }
                } else {
                    values.add(toSqlValue(value));
                }
            }

            sql.append(String.join(", ", columns));
            sql.append(") VALUES (");
            sql.append(String.join(", ", values));
            sql.append(");");

            statements.add(sql.toString());
        }

        return statements;
    }


    /*
     * =========================
     * ОБЩИЙ БИЛДЕР (универсальный)
     * =========================
     */
    private static List<String> buildInsertStatements(
            String table,
            List<Map<String, Object>> rows
    ) {

        List<String> insertStatements = new ArrayList<>();

        for (Map<String, Object> row : rows) {

            StringBuilder sql = new StringBuilder("INSERT INTO " + table + " (");

            List<String> columns = new ArrayList<>();
            List<String> values = new ArrayList<>();

            for (Map.Entry<String, Object> entry : row.entrySet()) {
                columns.add(entry.getKey());
                values.add(toSqlValue(entry.getValue()));
            }

            sql.append(String.join(", ", columns));
            sql.append(") VALUES (");
            sql.append(String.join(", ", values));
            sql.append(");");

            insertStatements.add(sql.toString());
        }

        return insertStatements;
    }


    /*
     * =========================
     * Object → SQL
     * =========================
     */
    private static String toSqlValue(Object value) {

        if (value == null)
            return "NULL";

        if (value instanceof Boolean)
            return (Boolean) value ? "true" : "false";

        if (value instanceof Number)
            return value.toString();

        String str = value.toString().replace("'", "''");
        return "'" + str + "'";
    }
}
