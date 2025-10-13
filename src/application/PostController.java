package application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;



public class PostController {

	@FXML
    private Button buttonenvoyer;

    @FXML
    private TextArea zonetextecrit;
    
    
    @FXML
    private Label myLabel;

    @FXML
    private VBox postsContainer;
    
    @FXML
    private Image userimage;
   
    @FXML
    private int postId; // Initialize the post ID starting from 1
  
    @FXML
    public void initialize() {
  
    	 userimage = new Image(getClass().getResourceAsStream("/img/utilisateur.png"));
    	 postId = getLastPostId() + 1;
    	 loadAllPostsFromDatabase();
    }
    
    
    public String initializeusername() {
        String username = Utilisateur.getSharedUsername();
        
		return username;
    }
    public String initializefullname() {
    	String fullname = Utilisateur.getSharedfullname();
    	myLabel.setText("Hello: " + fullname);
		return fullname;
    }
    
    
    
    	
    
    

 
    @FXML
    void createNewPost(ActionEvent event) {
        // Obtenir le contenu de l'inputTextArea
        String contenutextarea = zonetextecrit.getText();

        if (contenutextarea.isEmpty()) {
            // Afficher un message d'erreur
        	System.out.println("post vide!!");
            showAlert("Erreur", "Vous ne pouvez pas envoyer un post vide!!");
            return; // Quitter la méthode sans créer un nouveau post
        } else {
            // Effacer l'inputTextArea
            zonetextecrit.clear();

            // recuperer le nom d'utilisateur de la base de données
            String fullname = initializefullname();
            String username = initializeusername();
            
            //recuperer la date 
            LocalDateTime heureactuelle = LocalDateTime.now();
            String formatheureactuelle = heureactuelle.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // Créer un nouveau post et l'ajouter au postsContainer
            VBox postBox = createPostBox(contenutextarea, fullname, formatheureactuelle);
            postsContainer.getChildren().add(0, postBox);
            

            // Enregistrer le nouveau post dans la base de données
            savePostToDatabase(postId, contenutextarea, heureactuelle, username);
            System.out.println(postId);
            // Increment post ID for the next post
            postId++;
            
            
        }
    }
    private void loadAllPostsFromDatabase() {
        String sql = "SELECT post.Id_Post, post.Content, post.DatePub, utilisateur.Nom, utilisateur.Prenom,utilisateur.role  FROM post JOIN utilisateur ON post.Id_user = utilisateur.Id_user ORDER BY post.DatePub DESC";

        try (Connection conn = DbConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("Id_Post");
                String content = rs.getString("Content");
                String dateTime = rs.getString("DatePub");
                String nom = rs.getString("Nom");
                String prenom = rs.getString("Prenom");
                String role = rs.getString("role");
                String fullname = nom + " " + prenom+ " - " +role;

                // Créer un nouveau post et l'ajouter au postsContainer
                VBox postBox = createPostBox(content, fullname, dateTime);
                postBox.setUserData(id); // Associer l'ID du post aux données utilisateur de la VBox
                postsContainer.getChildren().add(postBox);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Une erreur lors de recuperation des posts from database.");
        }
    }

    
    private int getLastPostId() {
        String sql = "SELECT MAX(Id_Post) FROM post";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1); // Récupérer l'ID maximum du post
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Une erreur lors de la récupération de l'ID du dernier post.");
        }
        return 0; // Retourner 0 s'il n'y a aucun post
    }

    
    
    
    
    private void savePostToDatabase(int id, String content, LocalDateTime dateTime, String username) {
        String sql = "INSERT INTO post (Id_Post, Content, DatePub, Id_user) VALUES (?, ?, ?, (SELECT Id_user FROM utilisateur WHERE username = ?))";

        try (Connection conn = DbConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.setString(2, content);
            stmt.setString(3, dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            stmt.setString(4, username);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Post enregistré avec succès dans la base de données.");
               
                
            } else {
                System.out.println("Aucun post enregistré dans la base de données.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Une erreur lors de l'enregistrement du post dans la base de données.");
        }
    }

   /* private VBox createPostBox(String content, String fullname, String dateTime) {
    	// Créer un HBox pour contenir l'image et le label
        HBox labelBox = new HBox();

       // Créer une ImageView pour l'image de l'utilisateur
        ImageView imageView = new ImageView(userimage);
        imageView.setFitHeight(20); // Définir la hauteur de l'image
        imageView.setFitWidth(20); // Définir la largeur de l'image

        // Créer un label avec le nom d'utilisateur et la date
        Label labelNomEtDate = new Label(fullname + " - " + dateTime);
        

        // Ajouter l'ImageView et le label à l'HBox
        labelBox.getChildren().addAll(imageView, labelNomEtDate);
        labelBox.setSpacing(5); // Set some space between the image and the text

        // Créer un nouveau TextArea avec le contenu du post
        TextArea postTextArea = new TextArea(content);
        postTextArea.setEditable(true); // Rendre le TextArea modifiable
        postTextArea.setWrapText(true); // Activer le retour à la ligne

     // Définir la largeur du nouveau TextArea
        postTextArea.setMinWidth(200);
        postTextArea.setPrefWidth(200);

     // Définir une hauteur fixe pour le nouveau TextArea
        postTextArea.setPrefHeight(100);

     // Définir l'ID du post comme données utilisateur pour le TextArea
        postTextArea.setUserData(postId);

        // Créer des boutons pour mettre à jour et supprimer le post
        Button buttonModifier = new Button("Update");
        Button buttonSupprimer = new Button("Delete");

     // Définir une taille plus petite pour les boutons
        buttonModifier.setPrefWidth(60);
        buttonSupprimer.setPrefWidth(60);

     // Créer un HBox pour contenir les boutons horizontalement
        HBox buttonsBox = new HBox(buttonModifier, buttonSupprimer);

        // Add event handlers for the buttons
        buttonModifier.setOnAction(event -> updatePost(postTextArea));
        buttonSupprimer.setOnAction(event -> deletePost(postTextArea));

        // Create a VBox to hold the post with the username, content, and buttons
        VBox postBox = new VBox(labelBox, postTextArea, buttonsBox);

        // Add some spacing between the elements of the postBox
        postBox.setSpacing(10);

        return postBox;
    }*/
    
    
    

    
    
    /*private void updatePost(TextArea postTextArea) {
        
       

        // Afficher une boîte de dialogue pour confirmer la mise à jour
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirmation de mise à jour");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText("Voulez-vous enregistrer les modifications de ce post ?");

        confirmationAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Réinitialiser l'état non éditable du TextArea
                postTextArea.setEditable(true);

                // Récupérer le contenu modifié
                String updatedContent = postTextArea.getText();

                // Récupérer le post ID associé au bouton de mise à jour
                Integer postId = (Integer) postTextArea.getUserData();
                System.out.println("Post ID to update: " + postId); // Debugging statement
                if (postId != null) {
                    // Implémenter l'opération de mise à jour dans la base de données en utilisant le postId
                    try (Connection conn = DbConnect.getConnection();) {
                        String sql = "UPDATE post SET Content = ? WHERE Id_Post = ?";
                        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                            stmt.setString(1, updatedContent);
                            stmt.setInt(2, postId); // Set the parameter index to 2
                            int rowsUpdated = stmt.executeUpdate();
                            if (rowsUpdated > 0) {
                                System.out.println("Post updated successfully in the database.");
                            } else {
                                System.out.println("No post updated in the database.");
                            }
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                        showAlert("Erreur", "Une erreur s'est produite lors de la mise à jour du post dans la base de données.");
                    }
                } else {
                    System.out.println("Post ID is null.");
                }
            } else {
                // Réinitialiser l'état non éditable du TextArea si la mise à jour est annulée
                postTextArea.setEditable(false);
            }
        });
    }*/
    private VBox createPostBox(String content, String fullname, String dateTime) {
        // Create HBox for user label and image
        HBox labelBox = new HBox();
        
        
        ImageView imageView = new ImageView(userimage);
        imageView.setFitHeight(20);
        imageView.setFitWidth(20);
        
        Label labelNomEtDate = new Label(fullname + " - " + dateTime);
        
        labelBox.getChildren().addAll(imageView, labelNomEtDate);
        labelBox.setSpacing(5);

        // Create TextArea for post content
        TextArea postTextArea = new TextArea(content);
        postTextArea.setEditable(false);
        postTextArea.setWrapText(true);
        postTextArea.setMinWidth(200);
        postTextArea.setPrefWidth(200);
        postTextArea.setPrefHeight(100);
        postTextArea.setUserData(postId);

        // Create buttons for updating and deleting post
        Button buttonModifier = new Button("Update");
        Button buttonSupprimer = new Button("Delete");
        buttonModifier.setPrefWidth(60);
        buttonSupprimer.setPrefWidth(60);

        // Create HBox for buttons
        HBox buttonsBox = new HBox(buttonModifier, buttonSupprimer);
        buttonsBox.getStyleClass().add("buttonsBox");

        // Add event handlers for buttons
        buttonModifier.setOnAction(event -> updatePost(postTextArea));
        buttonSupprimer.setOnAction(event -> deletePost(postTextArea));

        // Create VBox to hold the entire post
        VBox postBox = new VBox(labelBox, postTextArea, buttonsBox);
        postBox.setSpacing(10);

        return postBox;
    }

    
    private void updatePost(TextArea postTextArea) {
        // Save the original content to restore it if the user cancels the update
        String originalContent = postTextArea.getText();
        postTextArea.setEditable(true);
        postTextArea.requestFocus();

        // Create temporary save and cancel buttons
        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");

        // Add temporary buttons to the post box
        HBox buttonsBox = (HBox) postTextArea.getParent().getParent().lookup(".buttonsBox");
        buttonsBox.getChildren().addAll(saveButton, cancelButton);

        saveButton.setOnAction(event -> {
            // Get the updated content
            String updatedContent = postTextArea.getText();
            Integer postId = (Integer) postTextArea.getUserData();
            
            if (postId != null) {
                try (Connection conn = DbConnect.getConnection()) {
                    String sql = "UPDATE post SET Content = ? WHERE Id_Post = ?";
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, updatedContent);
                        stmt.setInt(2, postId);
                        int rowsUpdated = stmt.executeUpdate();
                        if (rowsUpdated > 0) {
                            System.out.println("Post updated successfully in the database.");
                        } else {
                            System.out.println("No post updated in the database.");
                        }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert("Erreur", "Une erreur s'est produite lors de la mise à jour du post dans la base de données.");
                    // Restore original content if update fails
                    postTextArea.setText(originalContent);
                }
            } else {
                System.out.println("Post ID is null.");
            }

            // Revert to non-editable mode and remove temporary buttons
            postTextArea.setEditable(false);
            buttonsBox.getChildren().removeAll(saveButton, cancelButton);
        });

        cancelButton.setOnAction(event -> {
            // Restore original content and revert to non-editable mode
            postTextArea.setText(originalContent);
            postTextArea.setEditable(false);
            buttonsBox.getChildren().removeAll(saveButton, cancelButton);
        });
    }

    
    

    private void deletePost(TextArea postTextArea) {
        // Afficher une boîte de dialogue de confirmation avant la suppression
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirmation");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText("Êtes-vous sûr de vouloir supprimer ce post ?");

        confirmationAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Remove the post from the UI
                postsContainer.getChildren().remove(postTextArea.getParent());

                // Retrieve the post ID associated with the delete button
                Integer postId = (Integer) postTextArea.getUserData();
                System.out.println("Post ID to delete: " + postId); // Debugging statement
                if (postId != null) {
                    // Implement the delete operation in the database using the postId
                    try (Connection conn = DbConnect.getConnection();) {
                        String sql = "DELETE FROM post WHERE Id_Post = ?";
                        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                            stmt.setInt(1, postId); // Set the parameter index to 1
                            int rowsDeleted = stmt.executeUpdate();
                            if (rowsDeleted > 0) {
                                System.out.println("Post deleted successfully from the database.");
                            } else {
                                System.out.println("No post deleted from the database.");
                            }
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                        showAlert("Erreur", "Une erreur s'est produite lors de la suppression du post dans la base de données.");
                    }
                } else {
                    System.out.println("Post ID is null.");
                }
            }
        });
    }

    
    
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }






	
    
    
}