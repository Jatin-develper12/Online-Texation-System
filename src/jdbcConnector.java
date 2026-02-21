import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.sql.*;
public class jdbcConnector {
    public static void main(String[] args) throws ClassNotFoundException{
        String url = "jdbc:mysql://localhost:3306/student";
        String username = "root";
        String password = "1234";
        String query = "select * from income;";
     try{
         Class.forName("com.mysql.jdbc.Driver");
         System.out.println("Driver loaded successfully");
     }
     catch (Exception e){
         System.out.println(e.getMessage());
     }
     try {
         Connection connection = DriverManager.getConnection(url, username, password);
         System.out.println("Connection established successfully");
         Statement stmt = connection.createStatement();
         ResultSet rs = stmt.executeQuery(query);
         while (rs.next()) {
             int id = rs.getInt("id");
             String name = rs.getString("name");
             String job_titlt = rs.getString("job_title");
             double salary = rs.getDouble("salary");
             System.out.println();
             System.out.println("=============================");
             System.out.println("ID " + id);
             System.out.println("=============================");
             System.out.println("Name " + name);
             System.out.println("=============================");
             System.out.println("Job title " + job_titlt);
             System.out.println("=============================");
             System.out.println("Salary " + salary);
             System.out.println("=============================");
         }
         rs.close();
         connection.close();stmt.close();
         System.out.println("Connection closed successfully");
     }
     catch(SQLException e){
         System.out.println(e.getMessage());
     }
    }
}
