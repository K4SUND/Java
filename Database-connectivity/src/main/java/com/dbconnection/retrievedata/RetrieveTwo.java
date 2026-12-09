package com.dbconnection.retrievedata;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.Scanner;

public class RetrieveTwo {

    public static void main(String[] args) {

        // read properties from retreive.properties file
        Properties props = new Properties();

        //read from file -- try catch
        try {
            props.load(Files.newInputStream(Path.of("config/retrieve.properties"), StandardOpenOption.READ));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        var dataSource = new MysqlDataSource();
        dataSource.setServerName(props.getProperty("serverName"));
        dataSource.setPort(Integer.parseInt(props.getProperty("port")));
        dataSource.setDatabaseName(props.getProperty("databaseName"));


        // we can use this for limit the result
        try {
            dataSource.setMaxRows(10);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        // query
        Scanner input = new Scanner(System.in);
        System.out.println("Album Name:");
//        System.out.println("Album Id:");
        String albumName = input.nextLine();
//        String albumId = input.nextLine();
        String queryOne = "SELECT * FROM music.albumview WHERE album_name='%s'".formatted(albumName);  //SELECT * FROM music.albumview WHERE album_name='Thriller';
//        String queryTwo = "SELECT * FROM music.artists WHERE artist_id=%s".formatted(albumId);  //SELECT * FROM music.artists WHERE artist_id=5;
//        String queryThree = "SELECT * FROM music.artists WHERE artist_id=%d".formatted(Integer.parseInt(albumId));  //SELECT * FROM music.artists WHERE artist_id=5;
//        String queryFour = """
//                WITH RankedRows AS (
//                SELECT *,
//                ROW_NUMBER() OVER (ORDER BY artist_id) AS row_num FROM music.artists )
//                SELECT * FROM RankedRows WHERE row_num <= 10""";

        try (
                Connection connection = dataSource.getConnection(
                        props.getProperty("user"),
                        System.getenv("PASSWORD")

                );


                // 2nd statement
                Statement statement = connection.createStatement()


        ) {
            System.out.println("Success!!!!!");
            ResultSet results = statement.executeQuery(queryOne);
//            ResultSet results = statement.executeQuery(queryTwo);
//            ResultSet results = statement.executeQuery(queryThree);   // 14 or album_id=3 gives error
//            ResultSet results = statement.executeQuery(queryFour);     // works in all vendors

            // check meta data of the response of the query
            var metaData = results.getMetaData();
            for (int i = 1; i <= metaData.getColumnCount(); i++) {
                System.out.printf("%-15s", metaData.getColumnName(i).toUpperCase());
            }

            System.out.println();

            while (results.next()) {
                for (int i = 1; i <= metaData.getColumnCount(); i++) {
                    System.out.printf("%-15s", results.getString(i));
                }
                System.out.println();

            }

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }


    }
}
