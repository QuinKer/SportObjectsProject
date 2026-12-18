package org.example;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SportRepository {
    private final String url;

    public SportRepository(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    public void initAndSave(List<SportObject> objects) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url)) {
            conn.setAutoCommit(false);

            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON;");
                st.execute("DROP TABLE IF EXISTS sport_objects;");
                st.execute("DROP TABLE IF EXISTS regions;");
                st.execute("DROP TABLE IF EXISTS registration_dates;");

                st.execute("""
                                CREATE TABLE regions (
                                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                                    name TEXT NOT NULL UNIQUE
                                );
                        """);

                st.execute("""
                                CREATE TABLE registration_dates (
                                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                                    reg_date TEXT NOT NULL UNIQUE
                                );
                        """);

                st.execute("""
                                CREATE TABLE sport_objects (
                                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                                    registry_number INTEGER NOT NULL UNIQUE,
                                    name TEXT NOT NULL,
                                    full_address TEXT NOT NULL,
                                    region_id INTEGER NOT NULL,
                                    date_id INTEGER NOT NULL,
                                    FOREIGN KEY (region_id) REFERENCES regions(id),
                                    FOREIGN KEY ( date_id) REFERENCES registration_dates(id)
                                );
                        """);
            }

            String insertRegion = "INSERT OR IGNORE INTO regions(name) VALUES (?)";
            String selectRegion = "SELECT id FROM regions WHERE name = ?;";
            String insertDate = "INSERT OR IGNORE INTO registration_dates(reg_date) VALUES (?);";
            String selectDate = "SELECT id FROM registration_dates WHERE reg_date = ?;";
            String insertObj = """
                        INSERT INTO sport_objects(registry_number, name, full_address, region_id, date_id)
                        VALUES (?, ?, ?, ?, ?);
                    """;

            try (PreparedStatement psInsReg = conn.prepareStatement(insertRegion);
                 PreparedStatement psSelReg = conn.prepareStatement(selectRegion);
                 PreparedStatement psInsDate = conn.prepareStatement(insertDate);
                 PreparedStatement psSelDate = conn.prepareStatement(selectDate);
                 PreparedStatement psInsObj = conn.prepareStatement(insertObj)) {

                for (SportObject obj : objects) {
                    psInsReg.setString(1, obj.getRegion());
                    psInsReg.executeUpdate();

                    psSelReg.setString(1, obj.getRegion());
                    int regionId;
                    try (ResultSet rs = psSelReg.executeQuery()) {
                        regionId = rs.getInt(1);
                    }

                    String dateVal = obj.getRegistrationDate().isEmpty() ? "Не указана" : obj.getRegistrationDate();
                    psInsDate.setString(1, dateVal);
                    psInsDate.executeUpdate();

                    psSelDate.setString(1, dateVal);
                    int dateId;
                    try (ResultSet rs = psSelDate.executeQuery()) {
                        dateId = rs.getInt(1);
                    }

                    psInsObj.setInt(1, obj.getRegistryNumber());
                    psInsObj.setString(2, obj.getName());
                    psInsObj.setString(3, obj.getFullAddress());
                    psInsObj.setInt(4, regionId);
                    psInsObj.setInt(5, dateId);
                    psInsObj.executeUpdate();
                }
            }

            conn.commit();
        }
    }

    public Map<String, Integer> getCountByRegionMergedMoscow() throws SQLException {
        String sql = """
                SELECT
                    CASE
                        WHEN r.name IN ('Москва', 'Московская область') THEN 'Москва и Московская область'
                        ELSE r.name
                    END AS merged_region,
                    COUNT(s.id) AS total
                FROM sport_objects s
                JOIN regions r on s.region_id = r.id
                GROUP BY merged_region
                ORDER BY total DESC, merged_region ASC;
                """;

        Map<String, Integer> stats = new LinkedHashMap<>();
        try (Connection conn = DriverManager.getConnection(url);
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                stats.put(rs.getString("merged_region") , rs.getInt("total"));
            }
        }
        return stats;
    }

    public double getAverageObjectsPerRegion() throws SQLException {
        String sql = """
            SELECT AVG(cnt) AS avg_count
            FROM (
                SELECT COUNT(s.id) AS cnt
                FROM sport_objects s
                JOIN regions r ON s.region_id = r.id
                GROUP BY r.id
            );
        """;

        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble("avg_count") : 0.0;
        }
    }

    public Map<String, Integer> getTop3Regions() throws SQLException {
        String sql = """
            SELECT r.name AS region_name, COUNT(s.id) AS total
            FROM sport_objects s
            JOIN regions r ON s.region_id = r.id
            GROUP BY r.id, r.name
            ORDER BY total DESC, r.name ASC
            LIMIT 3;
        """;

        Map<String, Integer> top3 = new LinkedHashMap<>();
        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                top3.put(rs.getString("region_name"), rs.getInt("total"));
            }
        }
        return top3;
    }
}
