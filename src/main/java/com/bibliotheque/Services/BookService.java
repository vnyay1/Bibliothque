package com.bibliotheque.Services;

import com.bibliotheque.dao.BookDao;
import com.bibliotheque.dao.CategoryDao;
import com.bibliotheque.dao.LoanDao;
import com.bibliotheque.entity.Book;
import com.bibliotheque.entity.Category;

import java.util.List;

// Règles des livres
public class BookService {

    private final BookDao bookDao = new BookDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final LoanDao loanDao = new LoanDao();

    public Book addBook(String title, String author, String isbn, Long categoryId) {
        if (isEmpty(title) || isEmpty(author) || isEmpty(isbn)) {
            throw new IllegalArgumentException("Titre, auteur et ISBN sont obligatoires");
        }
        if (bookDao.findByIsbn(isbn.trim()).isPresent()) {
            throw new IllegalStateException("Cet ISBN existe déjà");
        }
        Category category = categoryDao.find(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie introuvable : " + categoryId));

        Book book = new Book(title.trim(), author.trim(), isbn.trim(), category);
        bookDao.persist(book);
        return book;
    }

    public List<Book> listBooks() {
        return bookDao.findAll();
    }

    public List<Book> searchBooks(String keyword) {
        return isEmpty(keyword) ? bookDao.findAll() : bookDao.search(keyword.trim());
    }

    // Un livre qui a un historique de prêts ne peut pas être supprimé
    public void deleteBook(Long id) {
        if (!loanDao.findByBook(id).isEmpty()) {
            throw new IllegalStateException("Ce livre a des prêts, suppression impossible");
        }
        if (!bookDao.delete(id)) {
            throw new IllegalArgumentException("Livre introuvable : " + id);
        }
    }

    private boolean isEmpty(String text) {
        return text == null || text.isBlank();
    }
}
