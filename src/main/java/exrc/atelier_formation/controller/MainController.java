package exrc.atelier_formation.controller;


import exrc.atelier_formation.dao.FormationDAO;
import exrc.atelier_formation.dao.StudentDAO;
import exrc.atelier_formation.model.Formation;
import exrc.atelier_formation.model.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.List;

public class MainController {



    @FXML
    private ComboBox<Formation> formationComboBox;

    @FXML
    private TableView<Student> studentTableView;

    @FXML
    private TableColumn<Student, String> idColumn;

    @FXML
    private TableColumn<Student, String> nameColumn;

    @FXML
    private TableColumn<Student, Float> moyenneColumn;

    @FXML
    private Label formationAverageLabel;

    private final FormationDAO formationDAO = new FormationDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    private final ObservableList<Formation> formationList = FXCollections.observableArrayList();
    private final ObservableList<Student> studentList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {


            System.out.println("⚡ INITIALIZE OK ⚡");

        // colonnes
        idColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        nameColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        moyenneColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getMoyenne()));

        studentTableView.setItems(studentList);

        // charger formations
        loadFormations();

        // quand on change de formation → charger étudiants
        formationComboBox.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldF, newF) -> {
                    if (newF != null) {
                        loadStudentsForFormation(newF);
                    } else {
                        studentList.clear();
                        formationAverageLabel.setText("-");
                    }
                }
        );
    }

    private void loadFormations() {
        formationList.clear();
        formationList.addAll(formationDAO.findAll());
        formationComboBox.setItems(formationList);

        if (!formationList.isEmpty()) {
            formationComboBox.getSelectionModel().selectFirst();
        }
    }

    private void loadStudentsForFormation(Formation formation) {
        studentList.clear();
        List<Student> students = studentDAO.findByFormation(formation.getId());
        studentList.addAll(students);

        if (students.isEmpty()) {
            formationAverageLabel.setText("-");
        } else {
            double sum = 0;
            for (Student s : students) sum += s.getMoyenne();
            double avg = sum / students.size();
            formationAverageLabel.setText(String.format("%.2f", avg));
        }
    }

    /* ================== FORMATION CRUD ================== */

    @FXML
    private void onAddFormation() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouvelle formation");
        dialog.setHeaderText("Ajouter une formation");
        dialog.setContentText("Entrez id;nom (ex: F4;Spring Boot) :");

        dialog.showAndWait().ifPresent(text -> {
            try {
                String[] parts = text.split(";");
                Formation f = new Formation(parts[0].trim(), parts[1].trim());
                formationDAO.insert(f);
                loadFormations();
            } catch (Exception e) {
                showError(e.getMessage());
            }
        });
    }

    @FXML
    private void onEditFormation() {
        Formation selected = formationComboBox.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Aucune formation sélectionnée.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getName());
        dialog.setTitle("Modifier formation");
        dialog.setHeaderText("Modifier le nom de la formation " + selected.getId());
        dialog.setContentText("Nouveau nom :");

        dialog.showAndWait().ifPresent(newName -> {
            try {
                selected.setName(newName.trim());
                formationDAO.update(selected);
                loadFormations();
            } catch (SQLException e) {
                showError(e.getMessage());
            }
        });
    }

    @FXML
    private void onDeleteFormation() {
        Formation selected = formationComboBox.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Aucune formation sélectionnée.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer la formation " + selected.getName() + " ?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try {
                    formationDAO.delete(selected.getId());
                    loadFormations();
                } catch (SQLException e) {
                    showError(e.getMessage());
                }
            }
        });
    }

    /* ================== STUDENT CRUD ================== */

    @FXML
    private void onAddStudent() {
        Formation f = formationComboBox.getSelectionModel().getSelectedItem();
        if (f == null) {
            showError("Sélectionnez d'abord une formation.");
            return;
        }

        // ici tu peux ouvrir ton add-student-dialog.fxml
        // pour faire simple : petit formulaire via 3 TextInputDialog

        TextInputDialog d1 = new TextInputDialog();
        d1.setTitle("Ajouter étudiant");
        d1.setHeaderText("Nouveau étudiant pour " + f.getName());
        d1.setContentText("ID :");
        var optId = d1.showAndWait();
        if (optId.isEmpty()) return;

        TextInputDialog d2 = new TextInputDialog();
        d2.setTitle("Ajouter étudiant");
        d2.setHeaderText(null);
        d2.setContentText("Nom :");
        var optName = d2.showAndWait();
        if (optName.isEmpty()) return;

        TextInputDialog d3 = new TextInputDialog();
        d3.setTitle("Ajouter étudiant");
        d3.setHeaderText(null);
        d3.setContentText("Moyenne :");
        var optMoy = d3.showAndWait();
        if (optMoy.isEmpty()) return;

        try {
            float moy = Float.parseFloat(optMoy.get().trim());
            Student s = new Student(optId.get().trim(), optName.get().trim(), moy, f.getId());
            studentDAO.insert(s);
            loadStudentsForFormation(f);
        } catch (NumberFormatException e) {
            showError("La moyenne doit être un nombre.");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onEditStudent() {
        Student s = studentTableView.getSelectionModel().getSelectedItem();
        if (s == null) {
            showError("Aucun étudiant sélectionné.");
            return;
        }

        TextInputDialog d1 = new TextInputDialog(s.getName());
        d1.setTitle("Modifier étudiant");
        d1.setHeaderText("Modifier l'étudiant " + s.getId());
        d1.setContentText("Nom :");
        var optName = d1.showAndWait();
        if (optName.isEmpty()) return;

        TextInputDialog d2 = new TextInputDialog(String.valueOf(s.getMoyenne()));
        d2.setTitle("Modifier étudiant");
        d2.setHeaderText(null);
        d2.setContentText("Moyenne :");
        var optMoy = d2.showAndWait();
        if (optMoy.isEmpty()) return;

        try {
            float moy = Float.parseFloat(optMoy.get().trim());
            s.setName(optName.get().trim());
            s.setMoyenne(moy);
            studentDAO.update(s);

            Formation f = formationComboBox.getSelectionModel().getSelectedItem();
            loadStudentsForFormation(f);
        } catch (NumberFormatException e) {
            showError("La moyenne doit être un nombre.");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onDeleteStudent() {
        Student s = studentTableView.getSelectionModel().getSelectedItem();
        if (s == null) {
            showError("Aucun étudiant sélectionné.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer l'étudiant " + s.getName() + " ?",
                ButtonType.YES, ButtonType.NO);

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try {
                    studentDAO.delete(s.getId());
                    Formation f = formationComboBox.getSelectionModel().getSelectedItem();
                    loadStudentsForFormation(f);
                } catch (SQLException e) {
                    showError(e.getMessage());
                }
            }
        });
    }

    /* ================== UTIL ================== */

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
