package com.softmotion;

import com.softmotion.db.DatabaseExecutor;
import com.softmotion.db.DatabaseService;
import com.softmotion.xml.XmlExtractor;
import com.softmotion.xml.XmlService;
import groovy.xml.slurpersupport.GPathResult;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
public class GeneralService implements XmlExtractor, DatabaseExecutor {

    private final XmlService xmlService;
    private final DatabaseService dbService;

    @Override
    public void update() {
        ensureCreated();
        dbService.update();
    }

    private void ensureCreated() {
        List<String> tables = Arrays.stream(getTableNames().split("\n"))
                .filter(s -> !s.isBlank())
                .toList();
        for (String table : tables) {
            String tableName = xmlService.toManyName(table);
            if (!dbService.isTableExist(tableName)) {
                String query = getTableDdl(table);
                dbService.createTable(query);
            }
        }
    }

    @Override
    public void update(String tableName) {
        dbService.update(tableName);
    }

    @Override
    public String getTableNames() {
        return xmlService.getTableNames();
    }

    @Override
    public String getTableDdl(String tableName) {
        return xmlService.getTableDdl(tableName);
    }

    public void test() {
        GPathResult offer = xmlService.getTableByName("offer");
        List<String> ddls = xmlService.getOfferInsertDdl(offer);
        for (int i = 0; i < ddls.size(); i++) {
            String ddl = ddls.get(i);
            dbService.processStatement(ddl);
        }
    }
}
