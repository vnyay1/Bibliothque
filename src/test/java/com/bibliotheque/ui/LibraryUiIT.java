package com.bibliotheque.ui;

import com.bibliotheque.dao.*;
import com.bibliotheque.entity.*;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.FutureTask;
import java.util.function.Predicate;

/** Parcours JavaFX à exécuter sur la base de développement. */
public class LibraryUiIT {
    private final String tag = UUID.randomUUID().toString().substring(0, 12);
    private final Stage stage = new Stage();

    public static void main(String[] args) throws Exception {
        FutureTask<Void> test = new FutureTask<>(() -> {
            new LibraryUiIT().run();
            return null;
        });
        Platform.startup(test);
        try {
            test.get();
            System.out.println("OK : parcours JavaFX, services et persistance");
        } finally {
            Platform.exit();
        }
    }

    private void run() {
        LibraryApp app = new LibraryApp();
        CategoryDao categories = new CategoryDao();
        BookDao books = new BookDao();
        MemberDao members = new MemberDao();
        LoanDao loans = new LoanDao();
        try {
            app.start(stage);
            click("Catégories");
            fill("Nom", tag);
            click("Ajouter");
            Category category = categories.findByName(tag).orElseThrow();
            click("Adhérents");
            fill("Nom complet", tag);
            fill("Adresse e-mail", tag + "@example.org");
            fill("Mot de passe", tag);
            click("Inscrire");
            Member member = members.findByEmail(tag + "@example.org").orElseThrow();
            click("Livres");
            fill("Titre", tag);
            fill("Auteur", "Auteur test");
            fill("ISBN", tag);
            choose("Catégorie", x -> ((Category) x).getId().equals(category.getId()));
            click("Ajouter");
            Book book = books.findByIsbn(tag).orElseThrow();
            click("Prêts");
            choose("Adhérent", x -> ((Member) x).getId().equals(member.getId()));
            choose("Livre disponible", x -> ((Book) x).getId().equals(book.getId()));
            click("Emprunter");
            ListView<?> list = (ListView<?>) stage.getScene().lookup("#activeLoans");
            for (int i = 0; i < list.getItems().size(); i++) {
                Loan item = (Loan) list.getItems().get(i);
                if (item.getBook().getId().equals(book.getId())) {
                    list.getSelectionModel().select(i);
                    break;
                }
            }
            if (list.getSelectionModel().isEmpty() || books.find(book.getId()).orElseThrow().isAvailable())
                throw new AssertionError("Prêt absent");
            click("Rendre le livre sélectionné");
            List<Loan> history = loans.findByBook(book.getId());
            if (history.size() != 1 || history.get(0).getReturnDate() == null
                    || !books.find(book.getId()).orElseThrow().isAvailable())
                throw new AssertionError("Retour absent");
        } finally {
            try {
                books.findByIsbn(tag).ifPresent(book -> {
                    loans.findByBook(book.getId()).forEach(l -> loans.delete(l.getId()));
                    books.delete(book.getId());
                });
                members.findByEmail(tag + "@example.org").ifPresent(m -> members.delete(m.getId()));
                categories.findByName(tag).ifPresent(c -> categories.delete(c.getId()));
            } finally {
                stage.close();
                app.stop();
            }
        }
    }

    private void click(String label) {
        stage.getScene().getRoot().lookupAll(".button").stream().map(Button.class::cast)
                .filter(b -> label.equals(b.getText())).findFirst().orElseThrow().fire();
    }

    private void fill(String prompt, String value) {
        stage.getScene().getRoot().lookupAll(".text-field").stream().map(TextField.class::cast)
                .filter(f -> prompt.equals(f.getPromptText())).findFirst().orElseThrow().setText(value);
    }

    private void choose(String prompt, Predicate<Object> match) {
        ComboBox<?> box = stage.getScene().getRoot().lookupAll(".combo-box").stream().map(ComboBox.class::cast)
                .filter(c -> prompt.equals(c.getPromptText())).findFirst().orElseThrow();
        for (int i = 0; i < box.getItems().size(); i++) {
            if (match.test(box.getItems().get(i))) {
                box.getSelectionModel().select(i);
                return;
            }
        }
        throw new AssertionError(prompt);
    }
}
