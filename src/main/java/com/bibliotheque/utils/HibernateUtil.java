package com.bibliotheque.utils;

import com.bibliotheque.entity.Book;
import com.bibliotheque.entity.Category;
import com.bibliotheque.entity.Loan;
import com.bibliotheque.entity.Member;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

//Ce fichier est pour configurer Hibernate et créer une SessionFactory pour gérer les sessions
// avec la base de données. Il utilise les classes d'entité définies dans le projet
// pour générer le schéma de la base de données et fournir un accès aux données via Hibernate.
public class HibernateUtil {

    private static SessionFactory sessionFactory;

    static {
        try {
            Configuration configuration = new Configuration();
            //Il se base sur le fichier hibernate.properties pour les paramètres de configuration

            // Add annotated classes
            // Ajouter les classes d'entité pour que Hibernate puisse les gérer
            configuration.addAnnotatedClass(Book.class);
            configuration.addAnnotatedClass(Category.class);
            configuration.addAnnotatedClass(Loan.class);
            configuration.addAnnotatedClass(Member.class);

            // Build session factory
            //Pour créer la SessionFactory une seule fois à partir de la configuration
            sessionFactory = configuration.buildSessionFactory();


            System.out.println("SessionFactory created successfully!");

        } catch (Exception e) {
            System.err.println("SessionFactory creation failed: " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionInInitializerError(e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}