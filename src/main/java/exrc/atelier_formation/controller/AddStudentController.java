package exrc.atelier_formation.controller;


import exrc.atelier_formation.dao.StudentDAO;
import exrc.atelier_formation.model.Formation;
import exrc.atelier_formation.model.Student;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

public class AddStudentController {

    @FXML
    private TextField idField;

    @FXML
    private TextField nameField;

    @FXML
    private TextField moyenneField;

    private StudentDAO studentDAO = new StudentDAO();

    private Formation selectedFormation;

    public void setSelectedFormation(Formation formation) {
        this.selectedFormation = formation;
    }

    public boolean saveStudent() {
        String id = idField.getText();
        String name = nameField.getText();
        String moyStr = moyenneField.getText();

        if (id.isEmpty() || name.isEmpty() || moyStr.isEmpty()) {
            showAlert("Tous les champs sont obligatoires.");
            return false;
        }

        float moyenne;
        try {
            moyenne = Float.parseFloat(moyStr);
        } catch (NumberFormatException e) {
            showAlert("La moyenne doit être un nombre.");
            return false;
        }

        if (moyenne < 0 || moyenne > 20) {
            showAlert("La moyenne doit être comprise entre 0 et 20.");
            return false;
        }

        try {
            Student s = new Student(id, name, moyenne, selectedFormation.getId());
            studentDAO.insert(s);
            return true;
        } catch (Exception e) {
            showAlert(e.getMessage());
            return false;
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
