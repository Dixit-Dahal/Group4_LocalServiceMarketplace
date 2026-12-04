/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Database;

/**
 *
 * @author kael
 */
import java.sql.Connection;

public class Test {

    public static void main(String[] args) {

        Connection connection = DBConnection.getConnection();

        if (connection != null) {
            System.out.println("SETYU DATABASE IS WORKING!");
        } else {
            System.out.println("CONNECTION FAILED!");
        }
    }
}