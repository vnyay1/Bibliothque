package com.bibliotheque.dao;

import com.bibliotheque.entity.Book;
import com.bibliotheque.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class BookDao {

    // "join fetch" charge la catégorie en même temps que le livre
    private static final String SELECT = "select b from Book b join fetch b.category";

    // ===================== CREATE =====================

    // Créer un livre
    public Long persist(Book book) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(book);
            transaction.commit();
            return book.getId();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error persisting Book", e);
        }
    }

    // ===================== READ =====================

    // Trouver un livre par son id
    public Optional<Book> find(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " where b.id = :id", Book.class)
                    .setParameter("id", id)
                        .uniqueResultOptional();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Book", e);
        }
    }

    // Lister tous les livres
    public List<Book> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " order by b.title", Book.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all Books", e);
        }
    }

    // Trouver un livre par son ISBN
    public Optional<Book> findByIsbn(String isbn) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " where b.isbn = :isbn", Book.class)
                    .setParameter("isbn", isbn)
                    .uniqueResultOptional();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Book by ISBN", e);
        }
    }

    // Rechercher par titre ou auteur
    public List<Book> search(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT
                            + " where lower(b.title) like :k or lower(b.author) like :k", Book.class)
                    .setParameter("k", "%" + keyword.toLowerCase() + "%")
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error searching Books", e);
        }
    }

    // Lister les livres d'une catégorie
    public List<Book> findByCategory(Long categoryId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " where b.category.id = :cid", Book.class)
                    .setParameter("cid", categoryId)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Books by category", e);
        }
    }

    // Lister les livres disponibles
    public List<Book> findAvailable() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " where b.available = true", Book.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding available Books", e);
        }
    }

    // ===================== UPDATE =====================

    // Modifier un livre
    public Book update(Book book) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Book updated = session.merge(book);
            transaction.commit();
            return updated;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error updating Book", e);
        }
    }

    // ===================== DELETE =====================

    // Supprimer un livre (impossible s'il a des prêts)
    public boolean delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Book book = session.find(Book.class, id);
            if (book == null) {
                transaction.rollback();
                return false;
            }
            session.remove(book);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error deleting Book", e);
        }
    }

    // ===================== STATISTICS =====================

    // Nombre total de livres
    public Long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("select count(b) from Book b", Long.class)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting Books", e);
        }
    }

    // Nombre de livres disponibles
    public Long countAvailable() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select count(b) from Book b where b.available = true", Long.class)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting available Books", e);
        }
    }



}