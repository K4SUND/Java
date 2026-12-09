package com.dbconnection.executeandexecutequery;

import java.sql.*;

public class CRUDoperations {


    public static void main(String[] args) {
        try(
                Connection connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/music",
                        "root",
                        System.getenv("PASS")
                );
                Statement statement = connection.createStatement())
        {


            String tableName = "artists";
            String columnName = "artist_name";
//            String columnValue = "Bob Dylan";
            String columnValue = "Elf";

            // if query returns empty
            // means it's not there in db
//            if(!executeSelect(statement,tableName,columnName,columnValue))
//            {
//                System.out.println("Add this record");
//                executeInsert(statement,tableName,new String[]{columnName},new String[]{columnValue});
//            }

//            if(executeSelect(statement,tableName,columnName,columnValue))
//            {
////                executeDelete(statement,tableName,columnName,columnValue);
//                executeUpdate(statement,tableName,columnName,columnValue.toUpperCase(),columnName,columnValue);
//            }else{
//                System.out.println("No any records to delete");
//            }

            // test adding artist album
            insertArtistAlbum(statement,"Milton","Oruwaka Pawena");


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


    //function for insert statement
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

    // delete
    private static boolean executeDelete(Statement statement, String table, String columnName, String columnValue) throws SQLException {

        String query = "DELETE FROM %s WHERE %s='%s'".formatted(table, columnName, columnValue);
        System.out.println(query);
        statement.execute(query);

        int recordsDeleted = statement.getUpdateCount();
        if (recordsDeleted > 0) {
            // show empty
            executeSelect(statement, table, columnName, columnValue);
        }

        return recordsDeleted>0;

    }

    // update
    private static boolean executeUpdate(Statement statement,String table,String columnName,String columnValue, String matchedColumnName, String matchedColumnValue) throws SQLException{

        String query = "UPDATE %s SET %s='%s' WHERE %s='%s'".formatted(table,columnName,columnValue,matchedColumnName,matchedColumnValue);
        System.out.println(query);
        statement.execute(query);

        int recordsUpdated = statement.getUpdateCount();
        if (recordsUpdated > 0) {
            // show empty
            executeSelect(statement, table, columnName, columnValue);
        }

        return recordsUpdated>0;
    }

    private static void insertArtistAlbum(Statement statement,String artistName,String albumName) throws SQLException
    {
        // add artist into artists table
        String queryOne = "INSERT INTO artists(artist_name) VALUES(%s)".formatted(statement.enquoteLiteral(artistName));
        System.out.println(queryOne);

        // get the resulted id
        statement.execute(queryOne,Statement.RETURN_GENERATED_KEYS);
        ResultSet rs = statement.getGeneratedKeys();

        int artistId = (rs!=null && rs.next())?rs.getInt(1):-1;


        // add album into albums table using artist Id
        String queryTwo = "INSERT INTO albums(album_name,artist_id) VALUES(%s,%d)".formatted(statement.enquoteLiteral(albumName),artistId);
        System.out.println(queryTwo);

        // get the resulted id
        statement.execute(queryTwo,Statement.RETURN_GENERATED_KEYS);
        rs = statement.getGeneratedKeys();

        int albumId = (rs!=null && rs.next())?rs.getInt(1):-1;

        String[] songs = new String[]
                {
                        "Eda rea",
                        "Maga thotadee",
                        "Sundarathwayen piri"
                };

        for(int i=1;i<=songs.length;i++)
        {
            String queryThree = "INSERT INTO songs(track_number,song_title,album_id) VALUES(%d,%s,%d)".formatted(i,statement.enquoteLiteral(songs[i-1]),albumId);
            System.out.println(queryThree);
            statement.execute(queryThree);
        }

        executeSelect(statement,"albumview","artist_name",artistName);


    }


}
