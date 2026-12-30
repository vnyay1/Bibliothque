package com.bibliotheque.dao;

import com.bibliotheque.entity.Member;
import com.bibliotheque.entity.Role;
import com.bibliotheque.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class MemberDao {

    // ===================== CREATE =====================

    // Créer un membre (adhérent, bibliothécaire ou administrateur)
    public Long persist(Member member) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(member);
            transaction.commit();
            return member.getId();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error persisting Member", e);
        }
    }

    // ===================== READ =====================

    // Trouver un membre par son id
    public Optional<Member> find(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.find(Member.class, id));
        } catch (Exception e) {
            throw new RuntimeException("Error finding Member", e);
        }
    }

    // Lister tous les membres
    public List<Member> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Member m order by m.fullName", Member.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all Members", e);
        }
    }

    // Trouver un membre par son email (sert aussi pour la connexion)
    public Optional<Member> findByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Member m where m.email = :email", Member.class)
                    .setParameter("email", email)
                    .uniqueResultOptional();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Member by email", e);
        }
    }

    // Lister les membres selon leur rôle (ADMIN, LIBRARIAN ou MEMBER)
    public List<Member> findByRole(Role role) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Member m where m.role = :role", Member.class)
                    .setParameter("role", role)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding Members by role", e);
        }
    }

    // Rechercher par nom ou email
    public List<Member> search(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Member m where lower(m.fullName) like :k or lower(m.email) like :k",
                            Member.class)
                    .setParameter("k", "%" + keyword.toLowerCase() + "%")
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Error searching Members", e);
        }
    }

    // ===================== UPDATE =====================

    // Modifier un membre
    public Member update(Member member) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Member updated = session.merge(member);
            transaction.commit();
            return updated;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error updating Member", e);
        }
    }

    // ===================== DELETE =====================

    // Supprimer un membre (impossible s'il a des prêts)
    public boolean delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Member member = session.find(Member.class, id);
            if (member == null) {
                transaction.rollback();
                return false;
            }
            session.remove(member);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Error deleting Member", e);
        }
    }

    // ===================== STATISTICS =====================

    // Nombre total de membres
    public Long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("select count(m) from Member m", Long.class)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting Members", e);
        }
    }

    // Nombre de membres d'un rôle donné
    public Long countByRole(Role role) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select count(m) from Member m where m.role = :role", Long.class)
                    .setParameter("role", role)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting Members by role", e);
        }
    }
}