package com.bibliotheque.ui;

import java.util.function.Function;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

abstract class ScreenController {
    final VBox body = new VBox(12);
    final Label message = new Label();
    private final String title;

    ScreenController(String title) {
        this.title = title;
    }

    Scene scene(LibraryApp app) {
        HBox menu = new HBox(8,
                button("Livres", () -> app.open(new BooksController())),
                button("Catégories", () -> app.open(new CategoriesController())),
                button("Adhérents", () -> app.open(new MembersController())),
                button("Prêts", () -> app.open(new LoansController())));
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        message.setWrapText(true);
        VBox page = new VBox(14, menu, heading, body, message);
        VBox.setVgrow(body, Priority.ALWAYS);
        page.setPadding(new Insets(20));
        return new Scene(page, 820, 530);
    }

    abstract void refresh();

    void perform(Runnable action) {
        message.setText("");
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            message.setText(e.getMessage());
        } catch (RuntimeException | LinkageError e) {
            message.setText("Accès aux données impossible. Vérifiez la connexion à SQL Server.");
            e.printStackTrace();
        }
    }

    Button button(String label, Runnable action) {
        Button button = new Button(label);
        button.setOnAction(event -> perform(action));
        return button;
    }

    TextField field(String label) {
        TextField field = new TextField();
        field.setPromptText(label);
        field.setAccessibleText(label);
        return field;
    }

    <T> ComboBox<T> choice(String label, Function<T, String> format) {
        ComboBox<T> box = new ComboBox<>();
        box.setPromptText(label);
        box.setAccessibleText(label);
        box.setConverter(new StringConverter<>() {
            public String toString(T item) { return item == null ? "" : format.apply(item); }
            public T fromString(String text) { throw new UnsupportedOperationException(); }
        });
        return box;
    }

    <T> ListView<T> list(Function<T, String> format) {
        ListView<T> view = new ListView<>();
        view.setPlaceholder(new Label("Aucun résultat"));
        view.setCellFactory(v -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : format.apply(item));
            }
        });
        VBox.setVgrow(view, Priority.ALWAYS);
        return view;
    }

    <T> T required(T value, String label) {
        if (value == null) throw new IllegalArgumentException("Sélectionnez " + label + ".");
        return value;
    }
}
