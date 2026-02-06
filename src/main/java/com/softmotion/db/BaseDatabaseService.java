package com.softmotion.db;

import com.softmotion.db.config.DbConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;

public abstract class BaseDatabaseService implements DatabaseExecutor {
    protected final Connection connection = DbConfig.getConnection();
    @Override
    public void update() {
    }

    @Override
    public void update(String tableName) {

    }
    public void insert(String tableName) {

    }
    protected abstract Boolean isTableExist(String tableName);
    protected abstract void createTable(String query);
    protected abstract void validateStructure();
}
