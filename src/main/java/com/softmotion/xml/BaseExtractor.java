package com.softmotion.xml;

import com.softmotion.xml.config.XmlParserConfig;
import groovy.xml.slurpersupport.GPathResult;

import java.util.List;

public abstract class BaseExtractor implements XmlExtractor {
    protected final GPathResult root = XmlParserConfig.getRoot();

    @Override
    public String getTableNames() {
        GPathResult rootChildren = root.children();
        StringBuilder tableNames = new StringBuilder();
        System.out.println("\nТекущие таблицы в XML:");
        for (Object o : rootChildren) {
            GPathResult child = (GPathResult) o;
            if (!child.children().isEmpty()) {
                tableNames.append(child.name()).append("\n");
            }
        }
        return tableNames.toString();
    }

    @Override
    public String getTableDdl(String tableName) {
        tableName = toOneName(tableName);
        GPathResult neededTable = getTableByName(tableName);
        List<String> listOfColumns = listOfColumns(neededTable);
        StringBuilder tableDdl = new StringBuilder();
        tableDdl.append(
                "CREATE TABLE ".concat(toManyName(tableName)).concat("(\n")
        );
        boolean foundPrimaryKey = false;
        for(int i = 0; i < listOfColumns.size(); i++) {
            String columnName = listOfColumns.get(i);
            String sqlTypeOfColumn = getSqlTypeOfColumn(tableName, columnName);
            tableDdl.append(columnName.concat(" "));
            if(isPrimaryKey(columnName) && !foundPrimaryKey){
                foundPrimaryKey = true;
                String primaryKeySql = getPrimaryKeySql(tableName, columnName);
                tableDdl.append(primaryKeySql);
            }
            else{
                tableDdl.append(sqlTypeOfColumn);
            }
            if(isForeignKey(columnName)){
                String foreignKeySql = getForeignKeySql(columnName);
                tableDdl.append(",\n").append(foreignKeySql);
            }
            if(i + 1 == listOfColumns.size()){
                tableDdl.append("\n);");
            }
            else {
                tableDdl.append(",\n");
            }
        }
        return tableDdl.toString();
    }

    protected abstract GPathResult getTableByName(String tableName);
    protected abstract List<String> listOfColumns(GPathResult table);
    protected abstract String getSqlTypeOfColumn(String tableName, String columnName);
    protected abstract Boolean isForeignKey(String columnName);
    protected abstract Boolean isPrimaryKey(String columnName);
    protected abstract String getPrimaryKeySql(String tableName, String columnName);
    protected abstract String getForeignKeySql(String columnName);
    protected abstract String toOneName(String tableName);
    protected abstract String toManyName(String tableName);
}
