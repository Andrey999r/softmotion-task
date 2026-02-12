package com.softmotion.xml;

import com.softmotion.db.utils.SqlMapper;
import com.softmotion.domain.utils.EntitiesNameMapper;
import com.softmotion.exceptions.ExceptionModel;
import com.softmotion.xml.utils.AttributeExtractor;
import com.softmotion.xml.utils.DdlCreator;
import com.softmotion.xml.utils.ValueExtractor;
import groovy.xml.slurpersupport.GPathResult;

import java.time.Instant;
import java.util.*;

public class XmlService extends BaseExtractor {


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
    public String getSqlTypeOfColumn(String tableName, String columnName) {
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

    protected String getPrimaryKeySql(String tableName, String columnName) {
        if (tableName.equals("currency")) {
            return "TEXT PRIMARY KEY";
        }
        return "BIGSERIAL PRIMARY KEY"; // ⭐ вместо SERIAL
    }


    @Override
    protected String getForeignKeySql(String columnName) {
        String referencedTable = getTableNameByForeignKey(columnName);
        String table = EntitiesNameMapper.toManyName(referencedTable);
        return "CONSTRAINT " + "fk_" + columnName + "\n" +
                "FOREIGN KEY(" + columnName + ")\n" +
                "REFERENCES " + table + "(id)";
    }


    public List<String> getInsertDdls(GPathResult table) {
        String tableName = table.name();
        return switch (tableName) {
            case "category" -> DdlCreator.getCategoryInsertDdls(table);
            case "offer" -> DdlCreator.getOfferInsertDdls(table);
            case "currency" -> DdlCreator.getCurrencyInsertDdls(table);
            default -> List.of();
        };
    }

    public Map<String, String> getXmlStructure(GPathResult table) {
        Map<String, String> xmlStructure = new HashMap<>();
        List<String> columns = listOfColumns(table);
        for (String columnName : columns) {
            xmlStructure.put(columnName, getSqlTypeOfColumn(table.name(), columnName));
        }
        return xmlStructure;
    }

    public List<Map<String, Object>> getXmlRows(GPathResult table) {
        List<Map<String, Object>> rows = switch (table.name()) {
            case "currency" -> ValueExtractor.getAllCurrencyValues(table);
            case "offer" -> ValueExtractor.getAllOfferValues(table);
            case "category" -> ValueExtractor.getAllCategoryValues(table);
            default -> new ArrayList<>();
        };
        return rows;
    }
}






