package com.dbconnection.executeandexecutequery;

import java.sql.*;

public class ExecuteStatement {


    public static void main(String[] args) {


// load Driver instance to register it drivers
//        try {
//            Class.forName("com.mysql.jdbc.Driver");
//        } catch (ClassNotFoundException e) {
//            throw new RuntimeException(e);
//        }


        // not it is seaching registered drivers
        // so mysql drivers need here
        // but today no need to load and register mysql drivers manually
        try(
                Connection connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/music",
                        "root",
                        System.getenv("PASS")
                );
                Statement statement = connection.createStatement())
        {

//            String artist = "Elf";
//            String query = "SELECT * FROM artists WHERE artist_name='%s'".formatted(artist);
//
//
//            // Here The statement object stores information about that result internally.
//            boolean result = statement.execute(query);
//            System.out.println("Result:"+result);
//
//            //"Statement, what ResultSet was produced by your most recent execute() call?"
//            var rs = statement.getResultSet();
//            boolean found = (rs!=null && rs.next());
//            System.out.println("Artist was "+ (found ? "found":"not found"));


            String tableName = "artists";
            String columnName = "artist_name";
//            String columnValue = "Elf";
//            String columnValue = "Neil Young";
            String columnValue = "Bob Dylan";

            // if query returns empty
            // means it's not there in db
            if(!executeSelect(statement,tableName,columnName,columnValue))
            {
                System.out.println("Add this record");
                executeInsert(statement,tableName,new String[]{columnName},new String[]{columnValue});
            }




        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private static boolean printRecords(ResultSet resultSet) throws SQLException
    {
        boolean foundData = false;

        var metaData = resultSet.getMetaData();
        for(int i=1;i<=metaData.getColumnCount();i++)
        {
            System.out.printf("%-15s",metaData.getColumnName(i).toUpperCase());
        }
        System.out.println();

        while(resultSet.next())
        {
            for(int i=1;i<=metaData.getColumnCount();i++)
            {
                System.out.printf("%-15s",resultSet.getString(i));
            }
            System.out.println();

            // one record is done
            foundData = true;
        }

        return foundData;
    }

    // function for select statement
    private static  boolean executeSelect(Statement statement, String table, String columnName, String columnValue) throws SQLException {
        String query = "SELECT * FROM %s WHERE %s='%s'".formatted(table,columnName,columnValue);
        var result = statement.executeQuery(query);

        if(result!=null)
        {
            return printRecords(result);
        }

        // if query returns nothing it comes here
        return false;
    }

    private static boolean executeInsert(Statement statement,String table,String[] columnNames,String[] columnValues) throws SQLException
    {
        String columnNamesNew = String.join(",",columnNames);
        String columnValuesNew = String.join("','",columnValues);
        String query = "INSERT INTO %s(%s) VALUES ('%s')".formatted(table,columnNamesNew,columnValuesNew);

        System.out.println(query);
        boolean result = statement.execute(query);

//        System.out.println("insert result is "+result);

        int recordsInserted = statement.getUpdateCount();
        if(recordsInserted>0)
        {
            executeSelect(statement,table,columnNames[0],columnValues[0]);
        }

        return recordsInserted>0;
    }



}
