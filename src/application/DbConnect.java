package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnect {

	static String url = "jdbc:mysql://localhost/e_learning";
    static String user = "root";
    static String dbPassword = "";
    
    public  static Connection getConnection() throws SQLException 
    {
    	 
		return DriverManager.getConnection(url, user, dbPassword);
		
    }
}
