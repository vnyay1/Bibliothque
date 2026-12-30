package com.bibliotheque.dao;

import com.bibliotheque.entity.Loan;
import com.bibliotheque.entity.Member;
import com.bibliotheque.entity.Book;
import com.bibliotheque.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class LoanDao {

    // "join fetch" charge l'adhérent et le livre en même temps que le prêt
    private static final String SELECT =
            "select l from Loan l join fetch l.member join fetch l.book";

    // ===================== CREATE =====================

    // Créer un prêt
    public Long persist(Loan loan) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(loan);
            transaction.commit();
            return loan.getId();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error persisting Loan", e);
        }
    }

    // Créer un prêt ET mettre à jour le livre dans la même transaction
    public Long persistWithBook(Loan loan) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Book book = session.find(Book.class, loan.getBook().getId());
            if (book == null) {
                throw new IllegalArgumentException("Book not found: " + loan.getBook().getId());
            }
            if (!book.isAvailable()) {
                throw new IllegalStateException("Book is already loaned: " + book.getId());
            }

            book.setAvailable(false);
            loan.setBook(book);

            session.persist(loan);
            transaction.commit();
            return loan.getId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error persisting Loan with Book", e);
        }
    }
    // ===================== READ =====================

    // Trouver un prêt par son id
    public Optional<Loan> find(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " where l.id = :id", Loan.class)
                    .setParameter("id", id)
                    .uniqueResultOptional();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Loan", e);
        }
    }

    // Lister tous les prêts
    public List<Loan> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " order by l.loanDate desc", Loan.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all Loans", e);
        }
    }

    // Lister les prêts d'un adhérent
    public List<Loan> findByMember(Long memberId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " where l.member.id = :id", Loan.class)
                    .setParameter("id", memberId)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Loans by member", e);
        }
    }

    // Lister les prêts d'un livre
    public List<Loan> findByBook(Long bookId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " where l.book.id = :id", Loan.class)
                    .setParameter("id", bookId)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Loans by book", e);
        }
    }

    // Lister les prêts en cours (livre pas encore rendu)
    public List<Loan> findActive() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT + " where l.returnDate is null", Loan.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding active Loans", e);
        }
    }

    // Lister les prêts en retard
    public List<Loan> findOverdue(LocalDate today) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT
                            + " where l.returnDate is null and l.dueDate < :today", Loan.class)
                    .setParameter("today", today)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding overdue Loans", e);
        }
    }

    // ===================== UPDATE =====================

    // Modifier un prêt
    public Loan update(Loan loan) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Loan updated = session.merge(loan);
            transaction.commit();
            return updated;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error updating Loan", e);
        }
    }

    // Modifier un prêt ET son livre dans la même transaction (retour d'un livre)
    public Loan updateWithBook(Loan loan) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(loan.getBook());
            Loan updated = session.merge(loan);
            transaction.commit();
            return updated;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error updating Loan with Book", e);
        }
    }

    // ===================== DELETE =====================

    // Supprimer un prêt
    public boolean delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Loan loan = session.find(Loan.class, id);
            if (loan == null) {
                transaction.rollback();
                return false;
            }
            session.remove(loan);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error deleting Loan", e);
        }
    }

    // ===================== STATISTICS =====================

    // Nombre total de prêts
    public Long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("select count(l) from Loan l", Long.class)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting Loans", e);
        }
    }

    // Nombre de prêts en cours d'un adhérent
    public Long countActiveByMember(Member m) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select count(l) from Loan l where l.member.id = :id and l.returnDate is null",
                            Long.class)
                    .setParameter("id", m.getId())
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting active Loans", e);
        }
    }

    // Total des pénalités de retard
    public Double getTotalLateFees() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Double total = session.createQuery("select sum(l.lateFee) from Loan l", Double.class)
                    .uniqueResult();
            return total == null ? 0.0 : total;
        } catch (Exception e) {
            throw new RuntimeException("Error computing late fees", e);
        }
    }
}