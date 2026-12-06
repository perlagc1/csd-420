/*
 * Name: Perla Garcia Cavazos
 * Date: December 6, 2026
 * Course: CSD 420 - Advanced Java Programming
 * Assignment: Module 10.2 Programming Assignment
 * GitHub Repository: https://github.com/perlagc1/csd-420
 *
 * Description:
 * This program uses JavaFX and JDBC to display and update
 * fan information stored in a MySQL database.
 * The application allows users to retrieve a fan record
 * by ID and update the fan's first name, last name,
 * and favorite team.
 */

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GarciaStoreData extends Application {

    // Database connection settings for the assignment.
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/databasedb";
    private static final String DB_USER = "student1";
    private static final String DB_PASSWORD = "pass";

    // Text fields for fan information.
    private final TextField idField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField favoriteTeamField = new TextField();

    // Label used to display status messages.
    private final Label statusLabel = new Label();
        // Tracks the ID of the currently displayed record.
    private Integer displayedId = null;

        /**
     * Main method that starts the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        storeData();
    }

    /**
     * Launches the JavaFX application for displaying
     * and updating fan information.
     */
    public static void storeData() {
        launch(GarciaStoreData.class);
    }

    /**
     * Establishes a connection to the MySQL database.
     *
     * @return an active database connection
     * @throws SQLException if the connection fails
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DB_URL, DB_USER, DB_PASSWORD);
    }

        /**
     * Creates and displays the graphical user interface.
     *
     * @param primaryStage the main application window
     */
    @Override
    public void start(Stage primaryStage) {

        // Create the application title.
        Label titleLabel = new Label("Fan Information System");
        titleLabel.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;");

        // Create the action buttons.
        Button displayButton = new Button("Display");
        Button updateButton = new Button("Update");

        displayButton.setPrefWidth(100);
        updateButton.setPrefWidth(100);

        // Configure the ID field.
        idField.setPromptText("Enter fan ID");

        // Arrange the buttons horizontally.
        HBox buttonBox = new HBox(15, displayButton, updateButton);
        buttonBox.setAlignment(Pos.CENTER);

        // Configure the main layout.
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(25));
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        // Add the title and fan information fields.
        grid.add(titleLabel, 0, 0, 2, 1);
        grid.add(new Label("ID:"), 0, 1);
        grid.add(idField, 1, 1);
        grid.add(new Label("First Name:"), 0, 2);
        grid.add(firstNameField, 1, 2);
        grid.add(new Label("Last Name:"), 0, 3);
        grid.add(lastNameField, 1, 3);
        grid.add(new Label("Favorite Team:"), 0, 4);
        grid.add(favoriteTeamField, 1, 4);

        // Add the buttons and status message.
        grid.add(buttonBox, 0, 5, 2, 1);
        grid.add(statusLabel, 0, 6, 2, 1);

        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(350);

        // Register button event handlers.
        displayButton.setOnAction(e -> displayRecord());
        updateButton.setOnAction(e -> updateRecord());

        // Create and display the application window.
        Scene scene = new Scene(grid, 450, 380);
        primaryStage.setTitle("Fan Information System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

        /**
     * Retrieves and displays a fan record using the entered ID.
     */
    private void displayRecord() {

                // Reset the previously displayed record ID.
        displayedId = null;

        // Clear previously displayed information.
        firstNameField.clear();
        lastNameField.clear();
        favoriteTeamField.clear();

        try {
            // Validate and convert the entered ID.
            int id = Integer.parseInt(idField.getText().trim());

            // Prepare the SQL query.
            String sql = "SELECT firstname, lastname, favoriteteam "
                    + "FROM fans WHERE ID = ?";

            // Open the database connection and execute the query.
            try (Connection connection = getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, id);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                                                // Store the ID of the displayed record.
                        displayedId = id;

                        firstNameField.setText(
                                result.getString("firstname"));
                        lastNameField.setText(
                                result.getString("lastname"));
                        favoriteTeamField.setText(
                                result.getString("favoriteteam"));

                        statusLabel.setStyle("-fx-text-fill: green;");
                        statusLabel.setText(
                                "Record displayed successfully.");
                    } else {
                        statusLabel.setStyle("-fx-text-fill: red;");
                        statusLabel.setText(
                                "No record found with the entered ID.");
                    }
                }
            }

        } catch (NumberFormatException e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Please enter a valid integer ID.");

        } catch (SQLException e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Database error: " + e.getMessage());
        }
    }

        /**
     * Updates an existing fan record in the database.
     */
    private void updateRecord() {

        try {
            // Validate and convert the entered ID.
            int id = Integer.parseInt(idField.getText().trim());
            
            // Prevent accidental updates to a different record.
            if (displayedId == null || displayedId != id) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText(
                        "Please display the record before updating.");
                return;
            }

            // Retrieve the updated information.
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String favoriteTeam = favoriteTeamField.getText().trim();

            // Validate that all fields contain information.
            if (firstName.isEmpty() || lastName.isEmpty()
                    || favoriteTeam.isEmpty()) {

                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Please complete all fields.");
                return;
            }

            // Validate the maximum database field length.
            if (firstName.length() > 25 || lastName.length() > 25
                    || favoriteTeam.length() > 25) {

                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText(
                        "Each field must contain 25 characters or fewer.");
                return;
            }

            // Prepare the SQL update statement.
            String sql = "UPDATE fans SET firstname = ?, "
                    + "lastname = ?, favoriteteam = ? WHERE ID = ?";

            // Open the connection and update the record.
            try (Connection connection = getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, firstName);
                statement.setString(2, lastName);
                statement.setString(3, favoriteTeam);
                statement.setInt(4, id);

                int rowsUpdated = statement.executeUpdate();

                if (rowsUpdated > 0) {
                    statusLabel.setStyle("-fx-text-fill: green;");
                    statusLabel.setText(
                            "Record updated successfully.");
                } else {
                    statusLabel.setStyle("-fx-text-fill: red;");
                    statusLabel.setText(
                            "No record found with the entered ID.");
                }
            }

        } catch (NumberFormatException e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Please enter a valid integer ID.");

        } catch (SQLException e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Database error: " + e.getMessage());
        }
    }
}