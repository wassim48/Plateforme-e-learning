package application;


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

public class GrpController {
    @FXML
    private TableView<Groupe> Grptable;
    @FXML
    private Label conlabl;
    @FXML
    private TextField fielfGrp;
    @FXML
    private TableColumn<Groupe, Integer> idGrp;
    @FXML
    private TableColumn<Groupe, String> libGrp;
    
    public void initialize() {
        idGrp.setCellValueFactory(new PropertyValueFactory<>("Id"));
        libGrp.setCellValueFactory(new PropertyValueFactory<>("Libelle"));
        afficherData();
    }
    
    public void afficherData() {
        ObservableList<Groupe> Grp = FXCollections.observableArrayList();
        try {
            Connection connection = DbConnect.getConnection();
            Statement statement = connection.createStatement();
            ResultSet RS = statement.executeQuery("SELECT * FROM Groupe");
            while (RS.next()) {
                Grp.add(new Groupe(RS.getInt("Id_Grp"), RS.getString("Libelle")));
            }
            connection.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        Grptable.setItems(Grp);
    }
    
    public void ajoutGrp() {
        String libelle = fielfGrp.getText();
        if (libelle != null && !libelle.trim().isEmpty()) {
            try {
                Connection conn = DbConnect.getConnection();
                String insertQuery = "INSERT INTO Groupe (Libelle) VALUES (?)";
                PreparedStatement ps = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, libelle);
                ps.executeUpdate();
                conn.close();
                
                fielfGrp.clear();
                afficherData();

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
        	conlabl.setText("Libelle is empty!");
        }
    }
    
    public void SupGrp() {
    	Groupe Grp = Grptable.getSelectionModel().getSelectedItem();

        if (Grp == null) {
        	conlabl.setText("Selectionner un Group SVP !");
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
                    String deleteQuery = "DELETE FROM Groupe WHERE Id_Grp = ?";
                    PreparedStatement ps = conn.prepareStatement(deleteQuery);
                    ps.setInt(1, Grp.getId());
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
