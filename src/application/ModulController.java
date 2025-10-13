package application;

import javafx.scene.control.TextArea;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;

public class ModulController {

   

    @FXML
    private TableView<Modul> Modtable;

    @FXML
    private Label conlabl;
    @FXML
    private TextArea desfielGrp;
    @FXML
    private TextField libfiielGrp;

    @FXML
    private TableColumn<Modul,Integer> idMod;

    @FXML
    private TableColumn<Modul,String> libMod;
    @FXML
    private TableColumn<Modul,String> DescMod;
    
    public void initialize() {
    	idMod.setCellValueFactory(new PropertyValueFactory<>("Id"));
    	libMod.setCellValueFactory(new PropertyValueFactory<>("Libelle"));
    	DescMod.setCellValueFactory(new PropertyValueFactory<>("Description"));

        afficherData();
    }
    
    public void afficherData() {
        ObservableList<Modul> Modl = FXCollections.observableArrayList();
        try {
            Connection connection = DbConnect.getConnection();
            Statement statement = connection.createStatement();
            ResultSet RS = statement.executeQuery("SELECT * FROM Modul");
            while (RS.next()) {
            	Modl.add(new Modul(RS.getInt("Id_Modul"), RS.getString("Libelle"),RS.getString("description")));
            }
            connection.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        Modtable.setItems(Modl);
    }
    
    public void ajoutMod() {
        String libelle = libfiielGrp.getText();
        String descrip = desfielGrp.getText();
        if (libelle != null && !libelle.trim().isEmpty()) {
            try {
                Connection conn = DbConnect.getConnection();
                String insertQuery = "INSERT INTO Modul (Libelle,description) VALUES (?,?)";
                PreparedStatement ps = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, libelle);
                ps.setString(2, descrip);
                ps.executeUpdate();
                conn.close();
                
                libfiielGrp.clear();
                desfielGrp.clear();
                afficherData();

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
        	conlabl.setText("Libelle is empty!");
        }
    }
    
    public void SupMod() {
    	Modul Modl = Modtable.getSelectionModel().getSelectedItem();

    	if (Modl == null) {
    	    conlabl.setText("Selectionner un Modul SVP !");
    	    return;
    	}


        // Afficher une boîte de dialogue de confirmation
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText(null);
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce Groupe ?");

        // Attendre la réponse de l'utilisateur
        ButtonType buttonTypeYes = new ButtonType("Oui");
        ButtonType buttonTypeNo = new ButtonType("Non");
        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);

        // Récupérer la réponse de l'utilisateur
        alert.showAndWait().ifPresent(buttonType -> {
            if (buttonType == buttonTypeYes) {
                // L'utilisateur a cliqué sur "Oui", donc supprimer Groupe
                try {
                    Connection conn = DbConnect.getConnection();
                    String deleteQuery = "DELETE FROM Modul WHERE Id_Modul = ?";
                    PreparedStatement ps = conn.prepareStatement(deleteQuery);
                    ps.setInt(1, Modl.getId());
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