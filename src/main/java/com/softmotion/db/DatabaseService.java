package com.softmotion.db;

import com.softmotion.db.config.DbConfig;

import java.sql.*;

public class DatabaseService extends BaseDatabaseService{
    public void processStatement(String sql){
        Statement statement;
        try {
            statement = connection.createStatement();
            statement.execute(sql);
            statement.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createTable(String query) {
        processStatement(query);
    }

    @Override
    public void validateStructure() {

    }

    @Override
    public Boolean isTableExist(String tableName) {
        DatabaseMetaData dbmd = DbConfig.getDatabaseMetaData();
        ResultSet rs;
        try {
            rs = dbmd.getTables(null, null, tableName, new String[]{"TABLE"});
            boolean hasTable = rs.next();
            if (hasTable) {
                return true;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return false;
    }


}
