package com.softmotion;

import com.softmotion.db.DatabaseExecutor;
import com.softmotion.db.DatabaseService;
import com.softmotion.domain.utils.EntitiesNameMapper;
import com.softmotion.xml.XmlExtractor;
import com.softmotion.xml.XmlService;
import groovy.xml.slurpersupport.GPathResult;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
public class GeneralService implements XmlExtractor, DatabaseExecutor {

    private final XmlService xmlService;
    private final DatabaseService dbService;

    @Override
    public void update() {
        List<String> tables = Arrays.stream(getTableNames().split("\n"))
                .filter(s -> !s.isBlank())
                .toList();
        for (String table : tables) {
            update(table);
        }
    }

    private void ensureCreatedAndFilled(String tableName) {
        String creatingDdl = getTableDdl(tableName);
        dbService.createTable(creatingDdl);
        if(!dbService.doesTableHaveData(tableName)){
            String tableNorm = EntitiesNameMapper.toOneName(tableName);
            GPathResult table = xmlService.getTableByName(tableNorm);
            var insertDdls = xmlService.getInsertDdls(table);
            for(var insertDdl : insertDdls){
                dbService.processStatement(insertDdl);
            }
        }
    }

    @Override
    public void update(String tableName) {
        System.out.println("\n=== Обрабатываем таблицу: " + tableName + " ===");

        String tableNorm = EntitiesNameMapper.toOneName(tableName);
        GPathResult table = xmlService.getTableByName(tableNorm);
        ensureCreatedAndFilled(tableName);
        var xmlRows = xmlService.getXmlRows(table);
        xmlRows.forEach(row -> {
            AtomicInteger counter = new AtomicInteger();
            row.forEach((key, value) -> {
                System.out.println(key + " = " + value.toString());
                counter.getAndIncrement();
                if (counter.get() == 5) {
                    return;
                }
            });
        });
        dbService.update(EntitiesNameMapper.toManyName(tableName), xmlRows);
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
        // Тестовый метод
    }
}
