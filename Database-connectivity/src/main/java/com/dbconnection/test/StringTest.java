package com.dbconnection.test;

import java.util.Arrays;

public class StringTest {
    public static void main(String[] args) {

        String one = "First";
        String two = "Second";

        String[] stringArray = new String[]{one,two};
        System.out.println(Arrays.toString(stringArray));

        String now = String.join("','",stringArray);
        String now2 = String.join(",",stringArray);
        System.out.println(now);

        String query = "INSERT INTO %s(%s) VALUES ('%s')".formatted("music",now2,now);
        System.out.println(query);
    }

}
