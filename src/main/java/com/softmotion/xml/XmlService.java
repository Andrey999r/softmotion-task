package com.softmotion.xml;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.softmotion.db.utils.SqlMapper;
import com.softmotion.domain.entities.Currency;
import com.softmotion.domain.entities.Offer;
import com.softmotion.domain.utils.EntitiesNameMapper;
import com.softmotion.exceptions.ExceptionModel;
import com.softmotion.xml.utils.AttributeExtractor;
import groovy.xml.slurpersupport.GPathResult;

import java.time.Instant;
import java.util.*;

public class XmlService extends BaseExtractor {
    public String toManyName(String tableName) {
        return switch (tableName) {
            case "currency" -> "currencies";
            case "category" -> "categories";
            case "offer" -> "offers";
            default -> tableName;
        };
    }

    public String toOneName(String tableName) {
        return switch (tableName) {
            case "currencies" -> "currency";
            case "categories" -> "category";
            case "offers" -> "offer";
            default -> tableName;
        };
    }

    @Override
    public GPathResult getTableByName(String tableName) {
        for (Object o : root.children()) {
            GPathResult child = (GPathResult) o;
            for (Object obj : child.children()) {
                GPathResult nestedChild = (GPathResult) obj;
                if (nestedChild.name().equals(tableName)) {
                    return nestedChild;
                }
            }
        }
        ExceptionModel message = ExceptionModel.builder()
                .shortMessage("Нет такой таблицы как " + tableName)
                .timeOfException(Instant.now()).build();
        throw new IllegalArgumentException(message.toString());
    }

    public String getTableNameByForeignKey(String columnName) {
        for (Object o : root.children()) {
            GPathResult child = (GPathResult) o;
            for (Object obj : child.children()) {
                GPathResult nestedChild = (GPathResult) obj;
                if (columnName.contains(nestedChild.name())) {
                    return nestedChild.name();
                }
            }
        }
        return null;
    }


    @Override
    public List<String> listOfColumns(GPathResult table) {
        List<String> attributes = AttributeExtractor.getAttributes(table);
        Set<String> columns = new LinkedHashSet<>();
        for (Object o : table.children()) {
            GPathResult child = (GPathResult) o;
            columns.add(child.name());
        }
        attributes.addAll(columns);
        return attributes;
    }

    @Override
    protected String getSqlTypeOfColumn(String tableName, String columnName) {
        Class<?> entityType = EntitiesNameMapper.getClassOfEntity(tableName);
        Class<?> fieldType = EntitiesNameMapper.getEntityFieldType(entityType, columnName);
        return SqlMapper.toSqlType(fieldType);
    }

    @Override
    protected Boolean isForeignKey(String columnName) {
        if (getTableNameByForeignKey(columnName) == null) {
            return false;
        }
        columnName = columnName.toLowerCase();
        if (columnName.equals("id")) return false;
        return columnName.endsWith("id");
    }

    @Override
    protected Boolean isPrimaryKey(String columnName) {
        return columnName.equals("id") || columnName.equals("Id");
    }

    @Override
    protected String getPrimaryKeySql(String tableName, String columnName) {
        if (tableName.equals("currency")) {
            return "TEXT PRIMARY KEY";
        }
        return "SERIAL PRIMARY KEY";
    }

    @Override
    protected String getForeignKeySql(String columnName) {
        String referencedTable = getTableNameByForeignKey(columnName);
        String table = toManyName(referencedTable);
        return "CONSTRAINT " + "fk_" + columnName + "\n" +
                "FOREIGN KEY(" + columnName + ")\n" +
                "REFERENCES " + table + "(id)";
    }


    private List<Map<String, String>> getAllCurrencyFields(GPathResult currency) {
        List<Map<String, String>> entityFields = new ArrayList<>();
        GPathResult currencies = currency.parent();
        for (Object o : currencies.children()) {
            Map<String, String> values = new HashMap<>();

            GPathResult child = (GPathResult) o;
            List<GPathResult> fields = new ArrayList<>();
            Currency currencyEntity = new Currency();
            for (String fieldName : currencyEntity) {
                GPathResult field = (GPathResult) child.getProperty(fieldName);
                fields.add(field);
            }
            for (GPathResult field : fields) {
                for (Object obj : field) {
                    GPathResult field2 = (GPathResult) obj;
                    values.put(field2.name(), field2.text());
                }
            }
            entityFields.add(values);
        }
        return entityFields;
    }

    public List<Map<String, String>> getAllCategoryFields(GPathResult category) {
        List<Map<String, String>> result = new ArrayList<>();
        GPathResult categories = category.parent();

        for (Object o : categories.children()) {
            GPathResult child = (GPathResult) o;
            Map<String, String> values = new HashMap<>();

            String id = ((GPathResult) child.getProperty("@id")).text();
            String parentId = child.getProperty("@parentId") != null
                    ? ((GPathResult) child.getProperty("@parentId")).text()
                    : null;
            String name = child.text();

            values.put("id", id);
            if (parentId != null) {
                values.put("parentId", parentId);
            }
            values.put("name", name);

            result.add(values);
        }

        return result;
    }
    public List<String> getCategoryInsertStatements(GPathResult category) {
    List<Map<String, String>> allCategories = getAllCategoryFields(category);
    List<String> insertStatements = new ArrayList<>();

    for (Map<String, String> categoryData : allCategories) {
        StringBuilder sql = new StringBuilder("INSERT INTO categories (");

        List<String> columns = new ArrayList<>();
        List<String> values = new ArrayList<>();

        for (Map.Entry<String, String> entry : categoryData.entrySet()) {
            columns.add(entry.getKey());

            String value = entry.getValue();
            if (value != null && !value.isEmpty()) {
                value = value.replace("'", "''");
                values.add("'" + value + "'");
            } else {
                values.add("NULL");
            }
        }

        sql.append(String.join(", ", columns));
        sql.append(") VALUES (");
        sql.append(String.join(", ", values));
        sql.append(");");

        insertStatements.add(sql.toString());
    }

    return insertStatements;
}

    private List<Map<String, List<Object>>> getOfferData(GPathResult offer) {
        GPathResult offersParent = offer.parent();
        List<Map<String, List<Object>>> allOffersData = new ArrayList<>();

        for (Object o : offersParent.children()) {
            GPathResult offerNode = (GPathResult) o;
            Offer offerEntity = new Offer();

            Map<String, List<Object>> offerValues = new LinkedHashMap<>();

            offerValues.put("id", List.of(((GPathResult) offerNode.getProperty("@id")).text()));
            offerValues.put("available", List.of(((GPathResult) offerNode.getProperty("@available")).text()));

            for (String fieldName : offerEntity) {
                if (fieldName.equals("id") || fieldName.equals("available")) continue;

                GPathResult fieldNode = (GPathResult) offerNode.getProperty(fieldName);

                if (fieldName.equals("param")) {
                    List<Map<String, String>> paramList = new ArrayList<>();

                    if (fieldNode != null) {
                        for (Object pObj : fieldNode) {
                            GPathResult paramNode = (GPathResult) pObj;
                            Map<String, String> paramMap = new LinkedHashMap<>();

                            GPathResult nameAttr = (GPathResult) paramNode.getProperty("@name");
                            if (nameAttr != null) {
                                paramMap.put(nameAttr.text(), paramNode.text());
                                paramList.add(paramMap);
                            }
                        }
                    }

                    offerValues.put("param", new ArrayList<>(paramList));

                } else {
                    List<String> values = new ArrayList<>();
                    if (fieldNode != null) {
                        for (Object valObj : fieldNode) {
                            GPathResult valNode = (GPathResult) valObj;
                            values.add(valNode.text());
                        }
                    }
                    offerValues.put(fieldName, new ArrayList<>(values));
                }
            }

            allOffersData.add(offerValues);
        }

        return allOffersData;
    }

    public List<String> getOfferInsertDdl(GPathResult offer) {
        List<Map<String, List<Object>>> allOffers = getOfferData(offer);

        ObjectMapper objectMapper = new ObjectMapper();
        List<String> insertionDdls = new ArrayList<>();
        for (Map<String, List<Object>> offerData : allOffers) {
            String offerId = offerData.containsKey("id") && !offerData.get("id").isEmpty()
                    ? (String) offerData.get("id").get(0)
                    : "UNKNOWN";


            StringBuilder sql = new StringBuilder("INSERT INTO offers (");
            List<String> columns = new ArrayList<>();
            List<String> values = new ArrayList<>();

            for (Map.Entry<String, List<Object>> entry : offerData.entrySet()) {
                String column = entry.getKey();
                List<Object> valueList = entry.getValue();

                if (!valueList.isEmpty()) {
                    columns.add(column);

                    if (column.equals("param")) {
                        try {
                            Map<String, String> allParams = new HashMap<>();
                            for (Object paramObj : valueList) {
                                if (paramObj instanceof Map) {
                                    @SuppressWarnings("unchecked")
                                    Map<String, String> paramMap = (Map<String, String>) paramObj;
                                    allParams.putAll(paramMap);
                                }
                            }

                            if (!allParams.isEmpty()) {
                                String json = objectMapper.writeValueAsString(allParams);
                                json = json.replace("'", "''");
                                values.add("'" + json + "'::jsonb");
                            } else {
                                values.add("NULL");
                            }
                        } catch (Exception e) {
                            values.add("NULL");
                        }
                    } else {
                        Object value = valueList.get(0);
                        if (value instanceof String) {
                            String strValue = (String) value;
                            strValue = strValue.replace("'", "''");
                            values.add("'" + strValue + "'");
                        } else if (value instanceof Boolean) {
                            values.add((Boolean) value ? "true" : "false");
                        } else if (value instanceof Number) {
                            values.add(value.toString());
                        } else if (value == null) {
                            values.add("NULL");
                        } else {
                            values.add("'" + value.toString().replace("'", "''") + "'");
                        }
                    }
                }
            }

            sql.append(String.join(", ", columns));
            sql.append(") VALUES (");
            sql.append(String.join(", ", values));
            sql.append(");");
            insertionDdls.add(sql.toString());

        }
        return insertionDdls;
    }

    public List<String> getCurrencyInsertStatements(GPathResult currency) {
        List<Map<String, String>> allCurrencies = getAllCurrencyFields(currency);
        List<String> insertStatements = new ArrayList<>();

        for (Map<String, String> currencyData : allCurrencies) {
            StringBuilder sql = new StringBuilder("INSERT INTO currencies (");

            List<String> columns = new ArrayList<>();
            List<String> values = new ArrayList<>();

            for (Map.Entry<String, String> entry : currencyData.entrySet()) {
                columns.add(entry.getKey());

                String value = entry.getValue();
                if (value != null && !value.isEmpty()) {
                    value = value.replace("'", "''");
                    values.add("'" + value + "'");
                } else {
                    values.add("NULL");
                }
            }

            sql.append(String.join(", ", columns));
            sql.append(") VALUES (");
            sql.append(String.join(", ", values));
            sql.append(");");

            insertStatements.add(sql.toString());
        }

        return insertStatements;
    }


}






