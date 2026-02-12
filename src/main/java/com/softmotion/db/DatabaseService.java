package com.softmotion.db;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.softmotion.db.config.DbConfig;
import com.softmotion.exceptions.ExceptionModel;
import org.postgresql.util.PGobject;

import java.sql.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;


public class DatabaseService extends BaseDatabaseService {
    public static Object normalizeValueForDB(Object value, String columnName) {
        if (value == null) return null;

        // Boolean поля: available
        if (value instanceof Boolean b) {
            return b;
        }

        // Если пришла строка
        if (value instanceof String s) {
            // Boolean строки
            if (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("false")) {
                return Boolean.parseBoolean(s);
            }

            // Пустая строка для vendorCode
            if (s.isEmpty() || s.equals("[]")) {
                return "";
            }

            // Числовые поля - преобразуем в Long
            if (columnName.equalsIgnoreCase("id") ||
                    columnName.equalsIgnoreCase("price") ||
                    columnName.equalsIgnoreCase("categoryid") ||
                    columnName.equalsIgnoreCase("count") ||
                    columnName.equalsIgnoreCase("parentid")) {
                try {
                    return Long.parseLong(s);
                } catch (NumberFormatException e) {
                    // Если не число, возвращаем 0
                    return 0L;
                }
            }

            // Для остальных строк - возвращаем как есть
            return s;
        }

        // Числа
        if (value instanceof Integer i) {
            return i.longValue(); // Преобразуем Integer в Long
        }
        if (value instanceof Long l) {
            return l;
        }
        if (value instanceof Double d) {
            return d;
        }

        // JSONB для param - преобразуем в JSON строку
        if (value instanceof Map<?, ?> m) {
            return m;
        }

        // Списки
        if (value instanceof List<?> l) {
            // Если пустой список - возвращаем пустую строку
            if (l.isEmpty()) {
                return "";
            }

            // Для picture берем первую картинку
            if (columnName.equalsIgnoreCase("picture")) {
                return l.get(0).toString();
            }

            // Для vendorCode соединяем через запятую
            if (columnName.equalsIgnoreCase("vendorcode")) {
                return l.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(", "));
            }

            // Для param (список Map) возвращаем как есть
            if (columnName.equalsIgnoreCase("param")) {
                return value;
            }

            // Для остальных списков возвращаем как строку
            return l.stream().map(String::valueOf).collect(Collectors.joining(", "));
        }

        return value.toString(); // fallback
    }

    public Connection getConnection() {
        Connection conn;
        try {
            conn = DriverManager.getConnection(DbConfig.CONNECTION_URL, DbConfig.USER, DbConfig.PASSWORD);
        } catch (SQLException e) {
            ExceptionModel message = ExceptionModel.builder()
                    .shortMessage("Ошибка подключения к бд")
                    .detailedMessage(e.getMessage())
                    .timeOfException(Instant.now())
                    .build();
            throw new RuntimeException(message.toString());
        }
        return conn;
    }

    private DatabaseMetaData getDatabaseMetaData() {

        DatabaseMetaData dbmd;
        try {
            dbmd = getConnection().getMetaData();
        } catch (SQLException e) {
            ExceptionModel message = ExceptionModel.builder()
                    .shortMessage("Не удалось получить метаданные")
                    .timeOfException(Instant.now())
                    .build();
            throw new RuntimeException(message.toString());
        }
        return dbmd;
    }

    public void processStatement(String sql) {
        try (Connection c = getConnection();
             Statement st = c.createStatement()) {

            st.execute(sql);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createTable(String query) {
        query = query.replace("CREATE TABLE", "CREATE TABLE IF NOT EXISTS");
        processStatement(query);
    }

    public boolean isSameStructure(String tableName, Map<String, String> xmlStructure) {
        ResultSet columns;
        try (Connection c = getConnection()) {
            DatabaseMetaData md = c.getMetaData();
            columns = md.getColumns(null, null, tableName, null);
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                String datatype = columns.getString("DATA_TYPE");
                if (!xmlStructure.containsKey(columnName) || !xmlStructure.get(columnName).equals(datatype)) {
                    return false;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    public Boolean isTableExist(String tableName) {
        ResultSet rs;
        try {
            rs = getDatabaseMetaData().getTables(null, null, tableName, null);
            boolean hasTable = false;
            while (rs.next()) {
                String name = rs.getString("TABLE_NAME");
                if (tableName.equalsIgnoreCase(name)) {
                    hasTable = true;
                    break;
                }
            }
            rs.close();
            return hasTable;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Boolean doesTableHaveData(String tableName) {
        String sql = "SELECT 1 FROM " + tableName + " LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(String tableName, List<Map<String, Object>> xmlRows) {

        for (Map<String, Object> xmlRow : xmlRows) {

            Object id = xmlRow.get("id");

            if (id == null) {
                System.out.println("Пропущена строка без id");
                continue;
            }

            Map<String, Object> dbRow = getRowById(tableName, id);


            boolean equal = areRowsEqual(dbRow, xmlRow);

            if (!equal) {
                updateRow(tableName, dbRow, xmlRow);
                System.out.println("✓ Обновлена строка id = " + id);
            }
        }
    }

    public Map<String, Object> getRowById(String tableName, Object id) {

        String sql = "SELECT * FROM " + tableName + " WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (id instanceof String s && s.matches("\\d+")) {
                ps.setLong(1, Long.parseLong(s));
            } else {
                ps.setObject(1, id);
            }


            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                ResultSetMetaData meta = rs.getMetaData();
                int columns = meta.getColumnCount();

                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= columns; i++) {
                    String column = meta.getColumnLabel(i);
                    Object value = rs.getObject(i);

                    row.put(column, value);
                }

                return row;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching row from " + tableName, e);
        }
    }

    public boolean areRowsEqual(Map<String, Object> row1, Map<String, Object> row2) {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode node1 = mapper.valueToTree(row1);
        JsonNode node2 = mapper.valueToTree(row2);
        return node1.equals(node2);
    }


    public void offerUpdater(List<Object> params, List<String> columnNames, String sql) {
        ObjectMapper mapper = new ObjectMapper();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.size(); i++) {
                Object value = params.get(i);
                String columnName = columnNames.get(i);

                if (columnName.equalsIgnoreCase("id") ||
                        columnName.equalsIgnoreCase("price") ||
                        columnName.equalsIgnoreCase("categoryid")) {
                    ps.setLong(i + 1, Long.parseLong(value.toString()));

                } else if (columnName.equalsIgnoreCase("count")) {
                    ps.setInt(i + 1, Integer.parseInt(value.toString()));

                } else if (columnName.equalsIgnoreCase("available")) {
                    ps.setBoolean(i + 1, Boolean.parseBoolean(value.toString()));

                } else if (columnName.equalsIgnoreCase("param")) {
                    PGobject jsonObject = new PGobject();
                    jsonObject.setType("jsonb");
                    jsonObject.setValue(mapper.writeValueAsString(value));
                    ps.setObject(i + 1, jsonObject);

                } else if (columnName.equalsIgnoreCase("description")) {
                    ps.setString(i + 1, value != null ? value.toString() : null);

                } else {
                    ps.setString(i + 1, value != null ? value.toString() : null);
                }
            }
            ps.executeUpdate();

        } catch (SQLException | JsonProcessingException ex) {
            throw new RuntimeException("Ошибка обновления offers: " + ex.getMessage(), ex);
        }
    }

    public void updateRow(String tableName,
                          Map<String, Object> rowActual,
                          Map<String, Object> rowNew) {

        if (rowNew == null || rowNew.isEmpty()) {
            deleteAllRow(tableName);
            return;
        }

        Object id = rowActual.get("id");
        StringBuilder sql = new StringBuilder("UPDATE " + tableName + " SET ");
        List<Object> params = new ArrayList<>();
        List<String> columnNames = new ArrayList<>();

        // Обеспечиваем детерминированный порядок итерации
        Map<String, Object> sortedNew = new LinkedHashMap<>(rowNew);

        for (String key : sortedNew.keySet()) {
            if (key.equalsIgnoreCase("id")) continue;

            Object newVal = sortedNew.get(key);
            Object oldVal = rowActual.get(key);
            if (!Objects.equals(newVal, oldVal)) {
                sql.append(key).append(" = ?, ");
                params.add(newVal);
                columnNames.add(key);
            }
        }

        if (params.isEmpty()) return;

        sql.delete(sql.length() - 2, sql.length());
        sql.append(" WHERE id = ?");
        params.add(id);
        columnNames.add("id");

        if (tableName.equalsIgnoreCase("offers")) {
            offerUpdater(params, columnNames, sql.toString());
        } else {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void deleteSomeData(String tableName,
                               Map<String, Object> rowActual,
                               Map<String, Object> rowNew) {

        Object id = rowActual.get("id");

        StringBuilder sql = new StringBuilder("UPDATE " + tableName + " SET ");

        List<String> toNull = new ArrayList<>();

        for (String key : rowActual.keySet()) {
            if (!rowNew.containsKey(key) && !key.equals("id")) {
                toNull.add(key);
            }
        }

        if (toNull.isEmpty()) return;

        for (String col : toNull) {
            sql.append(col).append(" = NULL, ");
        }

        sql.delete(sql.length() - 2, sql.length());
        sql.append(" WHERE id = ?");

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            ps.setObject(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void deleteAllRow(String tableName) {

        String sql = "DELETE FROM " + tableName;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


}
