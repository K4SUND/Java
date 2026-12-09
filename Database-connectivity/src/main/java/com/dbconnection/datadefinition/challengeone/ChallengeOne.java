package com.dbconnection.datadefinition.challengeone;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChallengeOne {

    public static void main(String[] args) {

        var dataSource = new MysqlDataSource();
        dataSource.setServerName("localhost");
        dataSource.setPort(3306);
        dataSource.setUser("root");
        dataSource.setPassword("Kkaa1122");
        dataSource.setDatabaseName("storefront");

        try (Connection connection = dataSource.getConnection()) {
            insertOrder(connection, new String[]{"Shoe","Shirt"});
//            deleteOrder(connection,2);
            deleteOrderTransaction(connection,3);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }

    private static int insertOrder(Connection connection,String[] items) throws SQLException {

        int orderId = -1;



        // create order date
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String orderDateTime = LocalDateTime.now().format(dtf);
        System.out.println(orderDateTime);


        // create order query
        String insertOrder = """
                INSERT INTO storefront.order(order_date) VALUES ('%s')""";
        String formattedString = insertOrder.formatted(orderDateTime);

        System.out.println(formattedString);

//        String insertOrderAlternative = """
//                INSERT INTO storefront.order(order_date) VALUES ('%1$tF %1$tT')""".formatted(LocalDateTime.now());
//        insertOrder.formatted(orderDateTime);

        //create order details query
        String insertOrderDetail = """
                    INSERT INTO storefront.order_details(order_id,item_description) VALUES(%d,%s)""";


        try (Statement statement = connection.createStatement()) {

            connection.setAutoCommit(false);

            int insertedRows = statement.executeUpdate(formattedString, Statement.RETURN_GENERATED_KEYS);
            // get the orderId
            if (insertedRows == 1) {
                var rs = statement.getGeneratedKeys();
                if (rs.next()) {
                    orderId = rs.getInt(1);
                }
            }


            int count = 0;
            for(String item:items)
            {
                formattedString = insertOrderDetail.formatted(orderId, statement.enquoteLiteral(item));
                insertedRows = statement.executeUpdate(formattedString);
                count+=insertedRows;
            }

            // add check
            if(count!=items.length)
            {
                orderId = -1;
                System.out.println("Not all items added successfully");
                connection.rollback();
            }else {

                connection.commit();

            }

        } catch (SQLException e) {
            connection.rollback();
            throw new RuntimeException(e);
        }finally {
            connection.setAutoCommit(true);
            return orderId;
        }



    }

    private static void deleteOrder(Connection connection, int orderId) throws SQLException {

        String deleteOrder = """
                    DELETE FROM storefront.order WHERE order_id=%d""".formatted(orderId);
        System.out.println(deleteOrder);

        try(
                Statement statement = connection.createStatement()
                ) {

            int deletedRecords = statement.executeUpdate(deleteOrder);
            System.out.println("Deleted: "+deletedRecords);

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }

    }


    private static void deleteOrderTransaction(Connection connection, int orderId) throws SQLException {

        String deleteOrderDetails = """
                    DELETE FROM storefront.order_details WHERE order_id=%d""".formatted(orderId);
        System.out.println(deleteOrderDetails);

        String deleteOrder= """
                    DELETE FROM storefront.order WHERE order_id=%d""".formatted(orderId);

        try(
                Statement statement = connection.createStatement()
        ) {

            connection.setAutoCommit(false);

            int deletedRecords = statement.executeUpdate(deleteOrderDetails);
            System.out.println("Deleted order details records: "+deletedRecords);

            deletedRecords = statement.executeUpdate(deleteOrder);
            System.out.println("Deleted order records: "+deletedRecords);

            connection.commit();

        } catch (SQLException e) {

            connection.rollback();
            throw new RuntimeException(e);
        }
        finally {
            connection.setAutoCommit(true);
        }



    }


    private static boolean executeSelect(Statement statement, String table, String columnName, String columnValue) throws SQLException {
        String query = "SELECT * FROM %s WHERE %s='%s'".formatted(table, columnName, columnValue);
        var result = statement.executeQuery(query);

        if (result != null) {
            return printRecords(result);
        }

        // if query returns nothing it comes here
        return false;
    }

    private static boolean printRecords(ResultSet resultSet) throws SQLException {
        boolean foundData = false;

        var metaData = resultSet.getMetaData();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            System.out.printf("%-15s", metaData.getColumnName(i).toUpperCase());
        }
        System.out.println();

        while (resultSet.next()) {
            for (int i = 1; i <= metaData.getColumnCount(); i++) {
                System.out.printf("%-15s", resultSet.getString(i));
            }
            System.out.println();

            // one record is done
            foundData = true;
        }

        return foundData;
    }

}
