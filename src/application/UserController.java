package application;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class UserController {
	Utilisateur Et = new Utilisateur();
	
	  @FXML
	  private Button RendrEs;

	  @FXML
	  private Button RendrEt;

	  @FXML
	  private Button Suoprimer;
	  @FXML
	  private Label conlabel;
	    

	    @FXML
	    private MenuButton groupMenuButton;
	    @FXML
	    private MenuButton groupMenuButtonEns;
	    @FXML
	    private MenuButton moduleMenuButton;

	    private int selectedGroup =0;
	    private ObservableList<Groupe> selectedGroups = FXCollections.observableArrayList();
	    private int selectedModule =0;
	
		@FXML 
		private TableView<Utilisateur> mytable ;
	
		@FXML
	    private TableColumn<Utilisateur, String> nomColumn ;
	    @FXML
	    private TableColumn<Utilisateur, String> prenomColumn;
	    @FXML
	    private TableColumn<Utilisateur, String> roleColumn;
	    @FXML
	    private TableColumn<Utilisateur, String> ActionColumn;
	    @FXML
	    private TableColumn<Utilisateur, String> telColumn;
	    @FXML
	    private TableColumn<Utilisateur, String> usernameColumn;
	    @FXML
	    private TableColumn<Utilisateur, String> emailColumn;
   
	
	
	
	public void initialize() {
		
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("Nom"));
        prenomColumn.setCellValueFactory(new PropertyValueFactory<>("Prenom"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("Email"));
        telColumn.setCellValueFactory(new PropertyValueFactory<>("Tel"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("Role"));

		// TODO Auto-generated method stub
		afficherData();
		populateGroups();
		populateGroupsEns();
		populateModules();
		
	}
	
	
	
	
	public void afficherData() {

		
		ObservableList<Utilisateur> Ut = FXCollections.observableArrayList();
	
	
	    try {
	        
	        Connection connection = DbConnect.getConnection();
	        Statement statement = connection.createStatement();
	
	        ResultSet RS = statement.executeQuery("SELECT * FROM utilisateur ");
	
	
	        
	        
	         while(RS.next()) {
	   
	        	 Ut.add(new Utilisateur(RS.getInt("Id_User"),RS.getString("Nom"),RS.getString("Prenom"),RS.getString("Tel"),RS.getString("Email"),RS.getString("UserName"),RS.getString("Passeword"),RS.getString("Role")));
	          
	        }
	        connection.close();
	    } catch (Exception e) {
	        System.out.println(e);
	    }
	    
	    
	    mytable.setItems(Ut);
	    
		
	}
	
	  public void populateGroupsEns() {
	        ObservableList<Groupe> groups = FXCollections.observableArrayList();

	        try {
	            Connection connection = DbConnect.getConnection();
	            Statement statement = connection.createStatement();
	            ResultSet RS = statement.executeQuery("SELECT * FROM groupe");

	            while (RS.next()) {
	                groups.add(new Groupe(RS.getInt("Id_Grp"), RS.getString("Libelle")));
	            }
	            connection.close();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        for (Groupe group : groups) {
	            CheckBox checkBox = new CheckBox(group.getLibelle());
	            checkBox.setOnAction(event -> {
	                if (checkBox.isSelected()) {
	                    selectedGroups.add(group);
	                } else {
	                    selectedGroups.remove(group);
	                }
	            });
	            MenuItem item = new MenuItem();
	            item.setGraphic(new VBox(checkBox));
	            groupMenuButtonEns.getItems().add(item);
	        }
	    }

	    public void populateModules() {
	        ObservableList<Modul> modules = FXCollections.observableArrayList();

	        try {
	            Connection connection = DbConnect.getConnection();
	            Statement statement = connection.createStatement();
	            ResultSet RS = statement.executeQuery("SELECT * FROM modul");

	            while (RS.next()) {
	                modules.add(new Modul(RS.getInt("Id_Modul"), RS.getString("Libelle"),RS.getString("description")));
	            }
	            connection.close();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        for (Modul module : modules) {
	            MenuItem item = new MenuItem(module.getLibelle());
	            item.setOnAction(event -> {
	                selectedModule = module.getId();
	                moduleMenuButton.setText(module.getLibelle());
	            });
	            moduleMenuButton.getItems().add(item);
	        }
	    }

	
	    

	    public void populateGroups() {
	        ObservableList<Groupe> groups = FXCollections.observableArrayList();

	        try {
	            Connection connection = DbConnect.getConnection();
	            Statement statement = connection.createStatement();
	            ResultSet RS = statement.executeQuery("SELECT * FROM groupe");

	            while (RS.next()) {
	                groups.add(new Groupe(RS.getInt("Id_Grp"), RS.getString("Libelle")));
	            }
	            connection.close();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        for (Groupe group : groups) {
	            MenuItem item = new MenuItem(group.getLibelle());
	            item.setOnAction(event -> {
	                selectedGroup = group.getId();
	                groupMenuButton.setText(group.getLibelle());
	            });
	            groupMenuButton.getItems().add(item);
	        }
	    }

	    @FXML
	    public void rendre_Etudiant() {
	        Utilisateur utili = mytable.getSelectionModel().getSelectedItem();

	        if (utili == null) {
	        	conlabel.setText("Please select an Utilisateur to update.");
	            return;
	        }
	        if (selectedGroup == 0) {
	        	conlabel.setText("Please select a group.");
	            return;
	        }

	        

	        try {
	            Connection conn = DbConnect.getConnection();
	            String updateQuery = "UPDATE utilisateur SET Role = ?, Id_Grp = ? WHERE Id_User = ?";
	            PreparedStatement ps = conn.prepareStatement(updateQuery);
	            ps.setString(1, "etudiant");
	            ps.setInt(2, selectedGroup);
	            ps.setInt(3, utili.getId());
	            ps.executeUpdate();
	            conn.close();

	            afficherData();
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	
	
	
	
	
	public void rendre_Enseigant()
	{
		Utilisateur utili = mytable.getSelectionModel().getSelectedItem();
        if (utili == null) {
        	conlabel.setText("Please select a User to update.");
            return;
        }

        if (selectedModule == 0) {
        	conlabel.setText("Please select a modul & group.");
            return;
        }
            try {
                Connection connection = DbConnect.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                    "UPDATE utilisateur SET Role = 'enseignant' WHERE Id_User = ?");
                statement.setInt(1, utili.getId());
                statement.executeUpdate();

                for (Groupe group : selectedGroups) {
                    PreparedStatement statement2 = connection.prepareStatement(
                        "INSERT INTO utilisateurensignermodul (Id_User, Id_Modul, Id_Grp) VALUES (?, ?, ?)");
                    statement2.setInt(1, utili.getId());
                    statement2.setInt(2, selectedModule);
                    statement2.setInt(3, group.getId());
                    statement2.executeUpdate();
                }

                connection.close();
                afficherData();
            } catch (Exception e) {
                e.printStackTrace();
            }
       
	}
	
	
	
	public void Supprime()
	{
		Utilisateur Utili = mytable.getSelectionModel().getSelectedItem();
	
	    if (Utili == null) {
	    	conlabel.setText("Selectionner un utilisateur SVP pour le suprimer.");
	        return;
	    }
	
	    // Afficher une boîte de dialogue de confirmation
	    Alert alert = new Alert(AlertType.CONFIRMATION);
	    alert.setTitle("Confirmation de suppression");
	    alert.setHeaderText(null);
	    alert.setContentText("Êtes-vous sûr de vouloir supprimer cet Utilisateur ?");
	
	    // Attendre la réponse de l'utilisateur
	    ButtonType buttonTypeYes = new ButtonType("Oui");
	    ButtonType buttonTypeNo = new ButtonType("Non");
	    alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);
	
	    // Récupérer la réponse de l'utilisateur
	    alert.showAndWait().ifPresent(buttonType -> {
	        if (buttonType == buttonTypeYes) {
	            // L'utilisateur a cliqué sur "Oui", donc supprimer l'encadrant
	            try {
	                Connection conn = DbConnect.getConnection();
	                String deleteQuery = "DELETE FROM utilisateur WHERE Id_User = ?";
	                PreparedStatement ps = conn.prepareStatement(deleteQuery);
	                ps.setInt(1, Utili.getId());
	                ps.executeUpdate();
	                conn.close();
	
	                afficherData();
	            } catch (SQLException e) {
	                e.printStackTrace();
	            }
	        }
	    });
	
	}


}
