package application;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class Utilisateur {
 
	private int Id ;
	private String Prenom;
    private String Tel;    
    private String Email;
    private String username ;
    private String password ;
    private String Role;
    
    public int getId() {
		return Id;
	}


	public void setId(int id) {
		Id = id;
	}

    private String Nom;
    public String getNom() {
		return Nom;
	}


	public void setNom(String nom) {
		Nom = nom;
	}


	public String getPrenom() {
		return Prenom;
	}


	public void setPrenom(String prenom) {
		Prenom = prenom;
	}


	public String getTel() {
		return Tel;
	}


	public void setTel(String tel) {
		Tel = tel;
	}


	public String getEmail() {
		return Email;
	}


	public void setEmail(String email) {
		Email = email;
	}


	public String getUsername() {
		return username;
	}


	public void setUsername(String username) {
		this.username = username;
	}


	public String getPassword() {
		return password;
	}


	public void setPassword(String password) {
		this.password = password;
	}


	public String getRole() {
		return Role;
	}


	public void setRole(String role) {
		Role = role;
	}







    
    public Utilisateur() {
    }
    
    
	public Utilisateur(int Id,String Nom, String Prenom, String Tel, String Email, String username, String password,
			String Role) {
		this.Id = Id ;
		this.Nom = Nom;
		this.Prenom = Prenom;
		this.Tel = Tel;
		this.Email = Email;
		this.username = username;
		this.password = password;
		this.Role = Role;
	}
	
	
	 @FXML
	 private TextField usernameField;
	 @FXML
	 private PasswordField passwordField;
	 @FXML
	 public Label myLabel;
	 @FXML
	 private Parent root;
	 String fullname;
	
    @FXML
    public void checkLogin() {
        String login = usernameField.getText();
        String suppliedPassword = passwordField.getText();
        String query = "SELECT Nom, Prenom, Role FROM utilisateur WHERE UserName = ? AND Passeword = ?";

        try (Connection connection = DbConnect.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, login);
            statement.setString(2, suppliedPassword);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    myLabel.setText("Invalid username or password.");
                    return;
                }
                String role = result.getString("Role");
                if (!"admin".equals(role)) {
                    myLabel.setText("You are not an admin.");
                    return;
                }
                setSharedUsername(login);
                setSharedfullname(result.getString("Nom") + " " + result.getString("Prenom") + " - " + role);
                switchToApp(login);
            }
        } catch (SQLException | IOException error) {
            myLabel.setText("Sign-in is unavailable.");
        }
    }

	private static String sharedUsername;

    public static String getSharedUsername() {
        return sharedUsername;
    }

    public static void setSharedUsername(String username) {
        sharedUsername = username;
    }
    
    private static String sharedfullname;
    
    public static String getSharedfullname() {
        return sharedfullname;
    }
    public static void setSharedfullname(String fullname) {
    	sharedfullname = fullname;
    }
   

     
    public  void switchToApp(String username) throws IOException {
    	 
        
    	FXMLLoader loader = new FXMLLoader(getClass().getResource("App.fxml"));
        Parent root = loader.load();
		Scene scene = new Scene(root);
        String css = this.getClass().getResource("application.css").toExternalForm();
		scene.getStylesheets().add(css);
        Stage stage = (Stage) myLabel.getScene().getWindow();// Get the current stage
        stage.setScene(scene);
        stage.setWidth(764);
        stage.setHeight(666);
        stage.setX(300);
		stage.setY(25);
		stage.setResizable(false);
	
        
        stage.show();
    }
}
