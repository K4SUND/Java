package com.dbconnection.transactionsandcommits;

import java.sql.*;
import java.util.Arrays;

public class CommitLearn {


    public static void main(String[] args) {

        try(
                Connection connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/music?continueBatchOnError=false",
                        "root",
                        "Kkaa1122"
                );
//                Connection connection = DriverManager.getConnection(
//                        "jdbc:mysql://localhost:3306/music",
//                        "root",
//                        "Kkaa1122"
//                );
                Statement statement = connection.createStatement())

        {
//            deleteArtistAlbumWithoutAtomic( connection,statement,"Milton","Milton");
            deleteArtistAlbumWithAtomic(connection,statement,"Milton","Oruwaka Pawena");
            executeSelect(statement,"albums","album_name","Oruwaka Pawena");
            executeSelect(statement,"albumview","album_name","Oruwaka Pawena");
            executeSelect(statement,"artists","artist_name","Milton");

        }catch (SQLException e)
        {
            throw  new RuntimeException(e);
        }

    }

    private static void deleteArtistAlbumWithoutAtomic(Connection connection,Statement statement,String artistName,String albumName) throws SQLException {
        System.out.println("AutoCommit status:"+connection.getAutoCommit());

        // delete query
        // remove from songs table
        String deleteQuery =
                """
                        DELETE FROM songs
                        WHERE album_id=(
                        SELECT album_id FROM albums
                        WHERE album_name='%s')
                        """.formatted(albumName);
        // executeUpdate -- return affected rows
        int deletedSongs = statement.executeUpdate(deleteQuery);
        System.out.printf("Deleted %d rows from songs%n",deletedSongs);

        //remove from albums table
        String deleteQueryTwo = "DELETE FROM albums WHERE album_name='%s'".formatted(albumName);
        int deletedAlbums = statement.executeUpdate(deleteQueryTwo);
        System.out.printf("Deleted %d rows from albums%n",deletedAlbums);

    }

    // here inside it is a transaction
    // so atomic
    private static void deleteArtistAlbumWithAtomic(Connection connection,Statement statement,String artistName,String albumName) throws SQLException {


        try{

            System.out.println("AutoCommit status:"+connection.getAutoCommit());
            // set autocommit to false
            connection.setAutoCommit(false);



            // delete query
            // remove from songs table
            String deleteQuery =
                    """
                            DELETE FROM songs
                            WHERE album_id=(
                            SELECT album_id FROM albums
                            WHERE album_name='%s')
                            """.formatted(albumName);
            // executeUpdate -- return affected rows
            int deletedSongs = statement.executeUpdate(deleteQuery);
            System.out.printf("Deleted %d rows from songs%n",deletedSongs);

            //remove from albums table

            String deleteQueryTwo = "DELETE FROM albums WHERE album_name='%s'".formatted(albumName);
            // here it adds error
//            String deleteQueryTwo = "DELETE FROM albums WHERE album_name='%s".formatted(albumName);
            int deletedAlbums = statement.executeUpdate(deleteQueryTwo);
            System.out.printf("Deleted %d rows from albums%n",deletedAlbums);

            //remove artist from artists table
            String deleteQueryThree = "DELETE FROM artists WHERE artist_name='%s'".formatted(artistName);
            int deletedArtists = statement.executeUpdate(deleteQueryThree);
            System.out.printf("Deleted %d rows from artists%n",deletedArtists);


            // commit the changes to db
            connection.commit();

        }catch (SQLException e)
        {
            // print the exception
            e.printStackTrace();
            // here it rollback the changes
            connection.rollback();
        }

        connection.setAutoCommit(true);

    }


    private static void deleteArtistAlbumWithAtomicWithBatched(Connection connection,Statement statement,String artistName,String albumName) throws SQLException {


        try{

            System.out.println("AutoCommit status:"+connection.getAutoCommit());
            // set autocommit to false
            connection.setAutoCommit(false);

            //queries
            String deleteQuery =
                    """
                            DELETE FROM songs
                            WHERE album_id=(
                            SELECT album_id FROM albums
                            WHERE album_name='%s')
                            """.formatted(albumName);

            String deleteQueryTwo = "DELETE FROM albums WHERE album_name='%s'".formatted(albumName);
            String deleteQueryThree = "DELETE FROM artists WHERE artist_name='%s'".formatted(artistName);

            // add batch
            statement.addBatch(deleteQuery);
            statement.addBatch(deleteQueryTwo);
            statement.addBatch(deleteQueryThree);

            // execute
            int[] results = statement.executeBatch();
            System.out.println(Arrays.toString(results));

            connection.commit();

        }catch (SQLException e)
        {
            // print the exception
            e.printStackTrace();
            // here it rollback the changes
            connection.rollback();
        }

        connection.setAutoCommit(true);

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
    private static  boolean executeSelect(Statement statement, String table, String columnName, String columnValue) throws SQLException
    {
        String query = "SELECT * FROM %s WHERE %s='%s'".formatted(table,columnName,columnValue);
        var result = statement.executeQuery(query);

        if(result!=null)
        {
            return printRecords(result);
        }

        // if query returns nothing it comes here
        return false;
    }
}
