package application;

import java.sql.Statement;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class AppController implements Initializable {
	
	
	
	@FXML 
	private BorderPane bp;
	@FXML
	private AnchorPane ap ;
	

 
	 @FXML
	 private Label GUlabel;
	 @FXML
	 private Label MDlabel;
	 @FXML
	 private Label GRlabel;
	 @FXML
	 private Label ETlabel;
	 @FXML
	 private Label NVlabel;
	 @FXML
	 private Label ENlabel;
	    
	
	 @Override
		public void initialize(URL arg0, ResourceBundle arg1) {
			// TODO Auto-generated method stub
		 Refresh();
			
		}

	public void Refresh()
	
	{
        try {
            
            Connection connection = DbConnect.getConnection();
            Statement statement = connection.createStatement();
            Statement statement2 = connection.createStatement();
            Statement statement3 = connection.createStatement();
            Statement statement4 = connection.createStatement();
            Statement statement5 = connection.createStatement();
            Statement statement6 = connection.createStatement();


            ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) Tu FROM utilisateur ");
            ResultSet resultSet2 = statement2.executeQuery("SELECT Count(*) Te FROM utilisateur WHERE Role LIKE 'etudiant'");
            ResultSet resultSet3 = statement3.executeQuery("SELECT Count(*) Ts FROM utilisateur WHERE Role LIKE 'enseignant'");
            ResultSet resultSet4 = statement4.executeQuery("SELECT Count(*) Tm FROM modul");
            ResultSet resultSet5 = statement5.executeQuery("SELECT COUNT(*) tg FROM groupe ");
            ResultSet resultSet6 = statement6.executeQuery("SELECT Count(*) Tnv FROM utilisateur WHERE Role LIKE 'New_user'");



            if (resultSet.next()) {
            	String us = resultSet.getString("Tu");
            	GUlabel.setText(us);
            }
            if(resultSet2.next())
            {
            	String Etud = resultSet2.getString("Te");
            	ETlabel.setText(Etud);
            }
            if(resultSet3.next())
            {
            	String Ens = resultSet3.getString("Ts");
            	ENlabel.setText(Ens);
            }
            if(resultSet4.next())
            {
            	String Mod = resultSet4.getString("Tm");
            	MDlabel.setText(Mod);
            }
            if(resultSet5.next())
            {
            	String Grp = resultSet5.getString("Tg");
            	GRlabel.setText(Grp);
            }
            if(resultSet6.next())
            {
            	String Nvu = resultSet6.getString("Tnv");
            	NVlabel.setText(Nvu);
            }
            connection.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        
	}
	
	public  void logout() throws IOException {
        
    	FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
        Parent root = loader.load();
		Scene scene = new Scene(root);
        String css = this.getClass().getResource("application.css").toExternalForm();
		scene.getStylesheets().add(css);
        Stage stage = (Stage) bp.getScene().getWindow();// Get the current stage
        stage.setWidth(500);
		stage.setHeight(400);
		stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }
	
	
	
	@FXML
	public void DASHBOARD()
	{
		bp.setCenter(ap);
	}
	public void GererUtilisateur(ActionEvent event)
	{
		loadPage("GererUtilisateur");
	}
	@FXML
	public void GererGroup(ActionEvent event)
	{
		loadPage("GererGroup");
	}
	@FXML
	public void GererModul(ActionEvent event)
	{
		loadPage("GererModul");
	}
	@FXML
	public void GererPost(ActionEvent event)
	{
		loadPage("GererPost");

	}
	public void loadPage (String page)
	{
		Parent root = null ;
		
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(page+".fxml"));
	        root = loader.load();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		bp.setCenter(root);
	}

	
	
}
