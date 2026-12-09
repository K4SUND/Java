package com.dbconnection.basic;

import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;

public class DriverManagerConnection {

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


        // 1. Driver manager
        try(Connection connection = DriverManager.getConnection(
                CONNECTION_STRING,
                username,
                String.valueOf(password)
        )){
            System.out.println("Success!!!!");
            Arrays.fill(password,' ');
        }catch (SQLException e)
        {
            throw  new RuntimeException(e);
        }


    }
}
