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

public class Retrieve {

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

        // query
        String queryOne = "SELECT * FROM music.artists";
        String albumName = "Tapestry";
        String queryTwo = "SELECT * FROM music.albumview WHERE album_name='%s'".formatted(albumName);

        try(
                Connection connection = dataSource.getConnection(
                        props.getProperty("user"),
                        System.getenv("PASSWORD")

                );


                // 2nd statement
                Statement statement = connection.createStatement()


                )
        {
            System.out.println("Success!!!!!");
//            ResultSet artists = statement.executeQuery(queryOne);
            ResultSet results = statement.executeQuery(queryTwo);

            // check meta data of the response of the query
            var metaData = results.getMetaData();

            for(int i=1;i<=metaData.getColumnCount();i++)
            {
                System.out.printf("%-5d %-15s %-10s %n",
                        i,
                        metaData.getColumnName(i),
                        metaData.getColumnTypeName(i));
            }

            System.out.println("=".repeat(50));

            for(int i=1;i<=metaData.getColumnCount();i++)
            {
                System.out.printf("%-15s",metaData.getColumnName(i).toUpperCase());
            }

            System.out.println();

            while(results.next())
            {
                for(int i=1;i<=metaData.getColumnCount();i++)
                {
                    System.out.printf("%-15s", results.getString(i));
                }
                System.out.println();

            }


//            while (results.next())
//            {
//                System.out.printf("%d %s %s %n", results.getInt("track_number"),results.getString("artist_name"),results.getString("song_title"));
//            }
        }
        catch (SQLException e)
        {
            throw  new RuntimeException(e);
        }


    }
}
