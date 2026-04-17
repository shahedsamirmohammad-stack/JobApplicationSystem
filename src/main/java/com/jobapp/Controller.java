package com.jobapp;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Alert.AlertType;
import javafx.util.Callback;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Controller {
    
    @FXML private TextField txtFullName;
    @FXML private TextArea txtAddress;
    @FXML private TextField txtPhone;
    @FXML private ComboBox<String> comboMaritalStatus;
    @FXML private DatePicker dateBirthdate;
    @FXML private Button btnUploadImage;
    @FXML private ImageView imgProfile;
    @FXML private ListView<String> listAvailableSkills;
    @FXML private ListView<String> listSelectedSkills;
    @FXML private Button btnMoveRight;
    @FXML private Button btnMoveLeft;
    @FXML private Button btnUploadCover;
    @FXML private TextArea txtCoverLetter;
    @FXML private Slider sliderFontSize;
    @FXML private Label lblFontSizeValue;
    @FXML private ColorPicker colorPicker;
    @FXML private Button btnSave;
    @FXML private BorderPane rootPane;
    
    private File selectedImageFile = null;
    
    @FXML
    public void initialize() {
        // Add marital status options
        comboMaritalStatus.getItems().addAll("Single", "Married", "Divorced");
        
        // Add available skills
        String[] skills = {"Java", "Python", "C++", "JavaScript", "SQL", 
                          "HTML/CSS", "Communication", "Teamwork", 
                          "Problem Solving", "Project Management"};
        listAvailableSkills.getItems().addAll(skills);
        
        // Disable dates after January 1, 2010
        dateBirthdate.setDayCellFactory(getDateCellFactory());
        
        // Font size slider listener
        sliderFontSize.valueProperty().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
                double fontSize = newValue.doubleValue();
                txtCoverLetter.setStyle("-fx-font-size: " + fontSize + "px;");
                lblFontSizeValue.setText(String.format("%.0f", fontSize));
            }
        });
        
        // Set default font size
        sliderFontSize.setValue(14);
    }
    
    private Callback<DatePicker, DateCell> getDateCellFactory() {
        return new Callback<DatePicker, DateCell>() {
            @Override
            public DateCell call(DatePicker param) {
                return new DateCell() {
                    @Override
                    public void updateItem(LocalDate item, boolean empty) {
                        super.updateItem(item, empty);
                        LocalDate cutoffDate = LocalDate.of(2010, 1, 1);
                        if (item.isAfter(cutoffDate)) {
                            setDisable(true);
                            setStyle("-fx-background-color: #ffcccc;");
                        }
                    }
                };
            }
        };
    }
    
    @FXML
    private void handleUploadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            try {
                Image image = new Image(selectedFile.toURI().toString());
                imgProfile.setImage(image);
                selectedImageFile = selectedFile;
                showAlert(AlertType.INFORMATION, "Success", "Image uploaded successfully!");
            } catch (Exception e) {
                showAlert(AlertType.ERROR, "Error", "Failed to load image: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleMoveRight() {
        String selectedSkill = listAvailableSkills.getSelectionModel().getSelectedItem();
        if (selectedSkill != null) {
            listAvailableSkills.getItems().remove(selectedSkill);
            listSelectedSkills.getItems().add(selectedSkill);
        }
    }
    
    @FXML
    private void handleMoveLeft() {
        String selectedSkill = listSelectedSkills.getSelectionModel().getSelectedItem();
        if (selectedSkill != null) {
            listSelectedSkills.getItems().remove(selectedSkill);
            listAvailableSkills.getItems().add(selectedSkill);
        }
    }
    
    @FXML
    private void handleUploadCoverLetter() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Cover Letter");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
                txtCoverLetter.setText(content.toString());
                showAlert(AlertType.INFORMATION, "Success", "Cover letter loaded successfully!");
            } catch (IOException e) {
                showAlert(AlertType.ERROR, "Error", "Failed to read file: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleColorChange() {
        Color color = colorPicker.getValue();
        String colorHex = String.format("#%02X%02X%02X",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255));
        rootPane.setStyle("-fx-background-color: " + colorHex + ";");
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        try {
            String fileName = txtFullName.getText().trim().replace(" ", "_") + "_" + 
                            new Random().nextInt(10000) + ".txt";
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
                writer.println("=== JOB APPLICATION ===");
                writer.println("Full Name: " + txtFullName.getText());
                writer.println("Address: " + txtAddress.getText());
                writer.println("Phone: " + txtPhone.getText());
                writer.println("Marital Status: " + comboMaritalStatus.getValue());
                writer.println("Birthdate: " + dateBirthdate.getValue().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                writer.println("Selected Skills: " + String.join(", ", listSelectedSkills.getItems()));
                writer.println("Cover Letter: ");
                writer.println(txtCoverLetter.getText());
                writer.println("Image Path: " + (selectedImageFile != null ? selectedImageFile.getPath() : "None"));
            }
            
            showAlert(AlertType.INFORMATION, "Success", "Application saved successfully to:\n" + fileName);
            
        } catch (IOException e) {
            showAlert(AlertType.ERROR, "Error", "Failed to save: " + e.getMessage());
        }
    }
    
    private boolean validateInput() {
        if (txtFullName.getText().trim().isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Full Name cannot be empty!");
            return false;
        }
        
        if (txtAddress.getText().trim().isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Address cannot be empty!");
            return false;
        }
        
        String phone = txtPhone.getText().trim();
        if (phone.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Phone Number cannot be empty!");
            return false;
        }
        if (!phone.matches("\\d{10,15}")) {
            showAlert(AlertType.ERROR, "Validation Error", "Phone Number must contain 10-15 digits only!");
            return false;
        }
        
        if (comboMaritalStatus.getValue() == null) {
            showAlert(AlertType.ERROR, "Validation Error", "Please select Marital Status!");
            return false;
        }
        
        if (dateBirthdate.getValue() == null) {
            showAlert(AlertType.ERROR, "Validation Error", "Please select Birthdate!");
            return false;
        }
        
        if (listSelectedSkills.getItems().isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Please select at least one skill!");
            return false;
        }
        
        if (txtCoverLetter.getText().trim().isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "Cover Letter cannot be empty!");
            return false;
        }
        
        if (selectedImageFile == null) {
            showAlert(AlertType.ERROR, "Validation Error", "Please upload a profile image!");
            return false;
        }
        
        return true;
    }
    
    @FXML
    private void handleExit() {
        Platform.exit();
    }
    
    @FXML
    private void handleAbout() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Job Application System");
        alert.setContentText("Application: Job Application System\n" +
                           "Purpose: Streamline job application process\n" +
                           "Developer: Your Name\n" +
                           "Version: 1.0");
        alert.showAndWait();
    }
    
    @FXML
    private void changeFontFamily(javafx.event.ActionEvent event) {
        MenuItem item = (MenuItem) event.getSource();
        String fontFamily = item.getText();
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-family: '" + fontFamily + "';");
    }
    
    @FXML
    private void changeFontSize(javafx.event.ActionEvent event) {
        MenuItem item = (MenuItem) event.getSource();
        String size = item.getText();
        int fontSize = 12;
        if (size.contains("Small")) fontSize = 12;
        else if (size.contains("Medium")) fontSize = 16;
        else if (size.contains("Large")) fontSize = 20;
        
        rootPane.setStyle(rootPane.getStyle() + "-fx-font-size: " + fontSize + "px;");
    }
    
    @FXML
    private void changeFontStyle(javafx.event.ActionEvent event) {
        MenuItem item = (MenuItem) event.getSource();
        String style = item.getText();
        String fontWeight = "normal";
        String fontStyle = "normal";
        
        if (style.equals("Bold")) fontWeight = "bold";
        else if (style.equals("Italic")) fontStyle = "italic";
        
        rootPane.setStyle(rootPane.getStyle() + 
                         "-fx-font-weight: " + fontWeight + ";" +
                         "-fx-font-style: " + fontStyle + ";");
    }
    
    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}