package com.baccalaureat.controller;

import com.baccalaureat.dao.CategoryDAO;
import com.baccalaureat.model.Category;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class CategoriesController {
    @FXML private TableView<Category> tableView;
    @FXML private TableColumn<Category, String> colName;
    @FXML private TextField txtCategoryName;
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnBack;

    private CategoryDAO categoryDAO;
    private ObservableList<Category> categories;

    @FXML
    public void initialize() {
        categoryDAO = new CategoryDAO();
        categories = FXCollections.observableArrayList();
        
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        tableView.setItems(categories);
        
        loadCategories();
        
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtCategoryName.setText(newSelection.getName());
            }
        });
    }

    private void loadCategories() {
        List<Category> categoryList = categoryDAO.findAll();
        categories.clear();
        categories.addAll(categoryList);
    }

    @FXML
    private void onAddClick() {
        String name = txtCategoryName.getText().trim();
        if (name.isEmpty()) {
            showError("Erreur", "Le nom de la catégorie ne peut pas être vide");
            return;
        }

        Category category = new Category(name);
        category.setOrderIndex(categories.size());
        
        if (categoryDAO.insert(category)) {
            loadCategories();
            txtCategoryName.clear();
            showInfo("Succès", "Catégorie ajoutée avec succès");
        } else {
            showError("Erreur", "Impossible d'ajouter la catégorie");
        }
    }

    @FXML
    private void onUpdateClick() {
        Category selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Erreur", "Veuillez sélectionner une catégorie à modifier");
            return;
        }

        String name = txtCategoryName.getText().trim();
        if (name.isEmpty()) {
            showError("Erreur", "Le nom de la catégorie ne peut pas être vide");
            return;
        }

        selected.setName(name);
        if (categoryDAO.update(selected)) {
            loadCategories();
            txtCategoryName.clear();
            showInfo("Succès", "Catégorie modifiée avec succès");
        } else {
            showError("Erreur", "Impossible de modifier la catégorie");
        }
    }

    @FXML
    private void onDeleteClick() {
        Category selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Erreur", "Veuillez sélectionner une catégorie à supprimer");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Êtes-vous sûr de vouloir supprimer la catégorie '" + selected.getName() + "' ?");
        
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            if (categoryDAO.delete(selected.getId())) {
                loadCategories();
                txtCategoryName.clear();
                showInfo("Succès", "Catégorie supprimée avec succès");
            } else {
                showError("Erreur", "Impossible de supprimer la catégorie");
            }
        }
    }

    @FXML
    private void onBackClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baccalaureat/view/main.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) btnBack.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
