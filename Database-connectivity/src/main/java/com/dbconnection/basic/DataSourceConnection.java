package com.dbconnection.basic;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;

public class DataSourceConnection {

    private final static String CONNECTION_STRING = "jdbc:mysql://localhost:3306/music";
    public static void main(String[] args) {

        String username = JOptionPane.showInputDialog(
                null,
                "Enter Database Username:"
        );

        JPasswordField pf = new JPasswordField();
        int okCxl = JOptionPane.showConfirmDialog(
                null,
                pf,
                "Enter Database Password:",
                JOptionPane.OK_CANCEL_OPTION
        );

        final char[] password = (okCxl==JOptionPane.OK_OPTION) ? pf.getPassword() : null;


        // 2. Data Source connection
        var dataSource = new MysqlDataSource();
//        dataSource.setURL(CONNECTION_STRING);
//
        dataSource.setServerName("localhost");
        dataSource.setPort(3306);
        dataSource.setDatabaseName("music");

        dataSource.setUser(username);
        dataSource.setPassword(String.valueOf(password));

        try(
//                Connection connection = dataSource.getConnection(
//                        username,
//                        String.valueOf(password)
//                )
                Connection connection = dataSource.getConnection()
        ){
            System.out.println("Success!!!!");
            Arrays.fill(password,' ');
        }catch (SQLException e)
        {
            throw  new RuntimeException(e);
        }


    }
}
