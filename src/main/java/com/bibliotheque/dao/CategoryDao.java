package com.bibliotheque.dao;

import com.bibliotheque.entity.Category;
import com.bibliotheque.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class CategoryDao {

    // ===================== CREATE =====================

    // Créer une catégorie
    public Long persist(Category category) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(category);
            transaction.commit();
            return category.getId();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error persisting Category", e);
        }
    }

    // ===================== READ =====================

    // Trouver une catégorie par son id
    public Optional<Category> find(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.find(Category.class, id));
        } catch (Exception e) {
            throw new RuntimeException("Error finding Category", e);
        }
    }

    // Lister toutes les catégories
    public List<Category> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Category c order by c.name", Category.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all Categories", e);
        }
    }

    // Trouver une catégorie par son nom
    public Optional<Category> findByName(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Category c where c.name = :name", Category.class)
                    .setParameter("name", name)
                    .uniqueResultOptional();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Category by name", e);
        }
    }

    // ===================== UPDATE =====================

    // Modifier une catégorie
    public Category update(Category category) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Category updated = session.merge(category);
            transaction.commit();
            return updated;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error updating Category", e);
        }
    }

    // ===================== DELETE =====================

    // Supprimer une catégorie ET tous les livres qu'elle contient
    public boolean delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Category category = session.find(Category.class, id);
            if (category == null) {
                transaction.rollback();
                return false;
            }

            session.createMutationQuery("delete from Book b where b.category.id = :id")
                    .setParameter("id", id)
                    .executeUpdate();

            session.remove(category);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error deleting Category", e);
        }
    }

    // ===================== STATISTICS =====================

    // Nombre total de catégories
    public Long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("select count(c) from Category c", Long.class)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting Categories", e);
        }
    }

    // Nombre de livres dans une catégorie
    public Long countBooks(Long categoryId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select count(b) from Book b where b.category.id = :id", Long.class)
                    .setParameter("id", categoryId)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting Books of Category", e);
        }
    }
}