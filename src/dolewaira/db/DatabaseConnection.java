package dolewaira.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseConnection {
    private static final Map<String, String> ENV = new HashMap<>();
    private static final String DEFAULT_PORT = "3306";

    static {
        loadEnvFile();
    }

    private static void loadEnvFile() {
        Path envPath = Path.of(".env");
        if (!Files.exists(envPath)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) {
                    continue;
                }
                String[] parts = trimmed.split("=", 2);
                if (parts.length == 2) {
                    ENV.put(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read .env file", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        String host = ENV.getOrDefault("DB_HOST", "localhost");
        String user = ENV.getOrDefault("DB_USER", "root");
        String password = ENV.getOrDefault("DB_PASSWORD", "");
        String database = ENV.getOrDefault("DB_NAME", "infoman_db");
        String port = ENV.getOrDefault("DB_PORT", DEFAULT_PORT);

        String url = String.format("jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&zeroDateTimeBehavior=CONVERT_TO_NULL", host, port, database);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            // JDBC driver should be available on classpath through Maven dependency.
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static void initializeSchema() throws SQLException {
        try (Connection connection = getConnection(); Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Establishment_Data (" +
                    "Establishment VARCHAR(80) PRIMARY KEY NOT NULL, " +
                    "Establishment_Address VARCHAR(80) NOT NULL, " +
                    "Employer_Name VARCHAR(70) NOT NULL, " +
                    "Male_Employees INT NOT NULL, " +
                    "Female_Employees INT NOT NULL"
                    + ")");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Employee_Data (" +
                    "Employee_ID VARCHAR(10) PRIMARY KEY NOT NULL, " +
                    "Employee_Name VARCHAR(100) NOT NULL, " +
                    "Establishment VARCHAR(80) NOT NULL, " +
                    "Age INT(3), " +
                    "Sex VARCHAR(6), " +
                    "Civil_Status VARCHAR(20), " +
                    "Employee_Address VARCHAR(100) NOT NULL, " +
                    "Weekly_Wage DECIMAL(8,2) NOT NULL, " +
                    "Dependents_No INT(2) NOT NULL, " +
                    "Service_Length VARCHAR(15) NOT NULL, " +
                    "Employee_Status VARCHAR(20) NOT NULL, " +
                    "Employee_Occupation VARCHAR(40) NOT NULL, " +
                    "Occupation_Years INT(2) NOT NULL, " +
                    "FOREIGN KEY (Establishment) REFERENCES Establishment_Data(Establishment)"
                    + ")");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Employee_Accident_Data (" +
                    "Employee_ID VARCHAR(10) NOT NULL, " +
                    "Accident_ID VARCHAR(10) PRIMARY KEY NOT NULL, " +
                    "Accident_Date DATE, " +
                    "Accident_Time TIME, " +
                    "Accident_Involved VARCHAR(25), " +
                    "Accident_Description VARCHAR(255), " +
                    "FOREIGN KEY (Employee_ID) REFERENCES Employee_Data(Employee_ID)"
                    + ")");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Injury_Data (" +
                    "Employee_ID VARCHAR(10) NOT NULL, " +
                    "Accident_ID VARCHAR(10) NOT NULL, " +
                    "Disability_Extent VARCHAR(60), " +
                    "Bodyparts_Affected VARCHAR(255), " +
                    "Disability_Start DATE, " +
                    "Disability_Work_Returned DATE, " +
                    "Disability_Days_Lost INT(4), " +
                    "Disability_Days_Charged INT(4), " +
                    "Agency_Involved VARCHAR(40), " +
                    "Agency_Part_Involved VARCHAR(40), " +
                    "Accident_Type VARCHAR(40), " +
                    "PRIMARY KEY (Employee_ID, Accident_ID), " +
                    "FOREIGN KEY (Employee_ID, Accident_ID) REFERENCES Employee_Accident_Data(Employee_ID, Accident_ID)"
                    + ")");
        }
    }
}
