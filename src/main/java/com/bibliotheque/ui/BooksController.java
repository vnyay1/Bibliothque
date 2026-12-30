package com.bibliotheque.ui;

import com.bibliotheque.Services.BookService;
import com.bibliotheque.Services.CategoryService;
import com.bibliotheque.entity.Book;
import com.bibliotheque.entity.Category;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

final class BooksController extends ScreenController {
    private final BookService service = new BookService();
    private final CategoryService categoryService = new CategoryService();
    private final TextField title = field("Titre");
    private final TextField author = field("Auteur");
    private final TextField isbn = field("ISBN");
    private final TextField search = field("Recherche");
    private final ComboBox<Category> category = choice("Catégorie", Category::getName);
    private final ListView<Book> books = list(b -> b.getTitle() + " — " + b.getAuthor() + "   "
            + b.getIsbn() + "   " + (b.isAvailable() ? "Disponible" : "En prêt"));

    BooksController() {
        super("Livres");
        search.setOnAction(e -> perform(this::searchBooks));
        body.getChildren().addAll(new FlowPane(8, 8, title, author, isbn, category, button("Ajouter", this::add)),
                new FlowPane(8, 8, search, button("Rechercher", this::searchBooks)), books,
                button("Supprimer le livre sélectionné", this::delete));
    }

    private void add() {
        Category selected = required(category.getValue(), "une catégorie");
        service.addBook(title.getText(), author.getText(), isbn.getText(), selected.getId());
        title.clear();
        author.clear();
        isbn.clear();
        search.clear();
        searchBooks();
    }

    private void delete() {
        Book selected = required(books.getSelectionModel().getSelectedItem(), "un livre");
        service.deleteBook(selected.getId());
        searchBooks();
    }

    private void searchBooks() {
        books.getItems().setAll(service.searchBooks(search.getText()));
    }

    void refresh() {
        category.getItems().setAll(categoryService.listCategories());
        searchBooks();
    }
}
