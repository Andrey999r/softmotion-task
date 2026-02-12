package com.softmotion.db;

public abstract class BaseDatabaseService implements DatabaseExecutor {
    @Override
    public void update() {
    }

    @Override
    public void update(String tableName) {

    }


    protected abstract void createTable(String query);

}
