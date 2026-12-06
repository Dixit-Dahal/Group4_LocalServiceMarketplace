/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;

import java.sql.Connection;
import java.sql.*;
/**
 *
 * @author Kael
 */
public class MySQLConnection implements DataConnection {
    
    @Override
    public Connection openConnection() {
        try{
            String database = "setyu";
            String username = "root";
            String password = "staticintFunc1(SQL)";
            
            Connection connection;
            connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/" + database, username, password
            );
            if (connection == null){
                System.out.println("Not Connected");
            }
            
            else{
                System.out.println("Connection Successful");
            }
            
            return connection;
        } catch(Exception e){
            System.out.println(e);
        }
        return null;         
    }
    
    @Override
public void closeConnection(Connection conn) {
    try {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }catch(Exception e) {
        System.out.print(e);
        }
    }
}

