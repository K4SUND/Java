package com.dbconnection.datadefinition;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateSchema {

    private static String USE_SCHEMA = "USE storefront";
    private static int MYSQL_DB_NOT_FOUND = 1049;

    public static void main(String[] args) {

        var dataSource = new MysqlDataSource();
        dataSource.setServerName("localhost");
        dataSource.setPort(3306);
        dataSource.setUser("root");
        dataSource.setPassword("Kkaa1122");

        try (Connection connection = dataSource.getConnection()) {

            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("SQLState of connection: " + metaData.getSQLStateType());
            System.out.println("Vendor: " + metaData.getDatabaseProductName());

            //check db is exist
            if (!checkSchema(connection)) {
                System.out.println("storefront schema does not exist");
                // create db
                setUpSchema(connection);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private static boolean checkSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();) {
            statement.execute(USE_SCHEMA);
        } catch (SQLException e) {
            e.printStackTrace();

//            System.err.println("SQLState: "+e.getSQLState());
//            System.err.println("ErrorCode: "+e.getErrorCode());
//            System.err.println("Message: "+e.getMessage());
//            return false;

            // vendor- MySQL
            // error code - 1049
            // then it is sure --  schema doesn't exist
            if (connection.getMetaData().getDatabaseProductName().equals("MySQL") && e.getErrorCode() == MYSQL_DB_NOT_FOUND) {
                return false;
            } else throw e;
        }
        return true;
    }

    private static void setUpSchema(Connection connection) {
        String createSchema = "CREATE SCHEMA storefront";

        String createOrder = """
                CREATE TABLE storefront.order(
                order_id int NOT NULL AUTO_INCREMENT,
                order_date DATETIME NOT NULL,
                PRIMARY KEY(order_id)
                )""";
        String createOrderDetails = """
                CREATE TABLE order_details
                (order_detail_id int NOT NULL AUTO_INCREMENT,
                item_description text,
                order_id int DEFAULT NULL,
                PRIMARY KEY(order_detail_id),
                CONSTRAINT fk FOREIGN KEY(order_id) REFERENCES storefront.order(order_id) ON DELETE CASCADE)""";

        try (Statement statement = connection.createStatement()) {
            System.out.println("Creating storefront DB");
            statement.execute(createSchema);

            // after db is there
            // it creates tables
            if (checkSchema(connection)) {
                statement.execute(createOrder);
                System.out.println("Order table created");
                statement.execute(createOrderDetails);
                System.out.println("Order Details table created");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }


    }
}
