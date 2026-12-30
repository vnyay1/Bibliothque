package com.bibliotheque.ui;

import com.bibliotheque.utils.HibernateUtil;
import javafx.application.Application;
import javafx.stage.Stage;

public class LibraryApp extends Application {
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Bibliothèque");
        stage.setMinWidth(650);
        stage.setMinHeight(450);
        open(new BooksController());
        stage.show();
    }

    void open(ScreenController controller) {
        stage.setScene(controller.scene(this));
        controller.perform(controller::refresh);
    }

    @Override
    public void stop() {
        try {
            HibernateUtil.shutdown();
        } catch (LinkageError ignored) {
            // Hibernate peut avoir échoué à démarrer.
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
