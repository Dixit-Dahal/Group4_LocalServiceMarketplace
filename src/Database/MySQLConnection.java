/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Database;
import java.sql.*;

/**
 *
 * @author asus
 */
public class MySQLConnection implements DataConnection{
    @Override
    public Connection openConnection() {
        try{
            String Database = "setyu_db";
            String username = "root";
            String password = "password";
            
            Connection connection;
            connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/" + Database, username, password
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
    public void closeConnection(Connection connection) {
        try{
            if (connection != null && !connection.isClosed()) {
            connection.close();
            System.out.println("Database connection closed.");
            }
        }catch(Exception e){
                    System.out.println(e);
                }
   }
    
    public static void main(String[] args) {
    MySQLConnection db = new MySQLConnection();
    db.openConnection();
    }
}
