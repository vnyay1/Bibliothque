package com.bibliotheque.ui;

import com.bibliotheque.Services.CategoryService;
import com.bibliotheque.entity.Category;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

final class CategoriesController extends ScreenController {
    private final CategoryService service = new CategoryService();
    private final ListView<Category> categories = list(c -> c.getName() + "   " + c.getDescription());
    private final TextField name = field("Nom");
    private final TextField description = field("Description");

    CategoriesController() {
        super("Catégories");
        body.getChildren().addAll(new FlowPane(8, 8, name, description, button("Ajouter", this::add)),
                categories, button("Supprimer la catégorie sélectionnée", this::delete));
    }

    private void add() {
        service.addCategory(name.getText(), description.getText());
        name.clear();
        description.clear();
        refresh();
    }

    private void delete() {
        Category selected = required(categories.getSelectionModel().getSelectedItem(), "une catégorie");
        service.deleteCategory(selected.getId());
        refresh();
    }

    void refresh() {
        categories.getItems().setAll(service.listCategories());
    }
}
