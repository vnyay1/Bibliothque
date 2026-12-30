package com.bibliotheque;

import com.bibliotheque.ui.LibraryApp;
import javafx.application.Application;

public class Main {
    public static void main(String[] args) {
        Application.launch(LibraryApp.class, args);
    }
}

/* Ancien programme de test des services.
import com.bibliotheque.dao.BookDao;
import com.bibliotheque.dao.CategoryDao;
import com.bibliotheque.dao.LoanDao;
import com.bibliotheque.dao.MemberDao;
import com.bibliotheque.entity.*;
import com.bibliotheque.Services.BookService;
import com.bibliotheque.Services.CategoryService;
import com.bibliotheque.Services.LoanService;
import com.bibliotheque.Services.MemberService;
import com.bibliotheque.utils.HibernateUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final CategoryDao categoryDao = new CategoryDao();
    private static final BookDao bookDao = new BookDao();
    private static final MemberDao memberDao = new MemberDao();
    private static final LoanDao loanDao = new LoanDao();
    private static final LoanService service = new LoanService();
    private static final BookService bookService = new BookService();
    private static final MemberService memberService = new MemberService();
    private static final CategoryService categoryService = new CategoryService();

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        // Suffixe unique : on peut relancer le Main sans erreur de doublon
        long n = System.currentTimeMillis() % 1_000_000;

        Category category = new Category("Test " + n, "Données de test");
        Member member = new Member("Testeur", "test" + n + "@mail.com", "0600000000", "pass123", Role.MEMBER);
        List<Book> books = new ArrayList<>();
        List<Long> loanIds = new ArrayList<>();
        Long extraMemberId = null;

        try {
            categoryDao.persist(category);
            memberDao.persist(member);
            for (int i = 1; i <= 5; i++) {
                Book book = new Book("Livre " + i, "Auteur", "T" + i + "-" + n, category);
                bookDao.persist(book);
                books.add(book);
            }
            Long memberId = member.getId();
            Long first = books.get(0).getId();
            //Pour récupére les première livre

            // 1. Prêt normal
            Loan loan = service.borrowBook(memberId, first);
            loanIds.add(loan.getId());
            check("Prêt créé", loan.getId() != null);
            check("Date limite = +14 jours", loan.getDueDate().equals(LocalDate.now().plusDays(14)));
            check("Livre indisponible", !bookDao.find(first).get().isAvailable());

            // 2. Cas refusés
            checkRefused("Livre déjà emprunté", () -> service.borrowBook(memberId, first));
            checkRefused("Livre inexistant", () -> service.borrowBook(memberId, -1L));
            checkRefused("Adhérent inexistant", () -> service.borrowBook(-1L, first));

            // 3. Maximum 3 prêts
            loanIds.add(service.borrowBook(memberId, books.get(1).getId()).getId());
            loanIds.add(service.borrowBook(memberId, books.get(2).getId()).getId());
            checkRefused("4e prêt refusé", () -> service.borrowBook(memberId, books.get(3).getId()));

            // 4. Retour à temps
            Loan returned = service.returnBook(loan.getId());
            check("Date de retour enregistrée", returned.getReturnDate() != null);
            check("Pas de pénalité", returned.getLateFee() == 0);
            check("Livre de nouveau disponible", bookDao.find(first).get().isAvailable());
            checkRefused("Double retour", () -> service.returnBook(loan.getId()));
            checkRefused("Prêt inexistant", () -> service.returnBook(-1L));

            // 5. Retard : on crée avec le DAO un prêt qui devait être rendu il y a 5 jours
            service.returnBook(loanIds.get(1)); // libère une place, pour ne pas tester la limite
            Loan late = new Loan(member, books.get(3),
                    LocalDate.now().minusDays(19), LocalDate.now().minusDays(5));
            loanIds.add(loanDao.persistWithBook(late));
            checkRefused("Prêt refusé si retard", () -> service.borrowBook(memberId, books.get(4).getId()));
            check("Pénalité = 5 jours x 2 DH", service.returnBook(late.getId()).getLateFee() == 10.0);

            // 6. Catégories
            Long categoryId = category.getId();
            checkRefused("Catégorie en double", () -> categoryService.addCategory("Test " + n, ""));
            checkRefused("Catégorie sans nom", () -> categoryService.addCategory(" ", ""));
            checkRefused("Catégorie avec livres non supprimée", () -> categoryService.deleteCategory(categoryId));
            Category empty = categoryService.addCategory("Vide " + n, "");
            categoryService.deleteCategory(empty.getId());
            check("Catégorie vide supprimée", categoryDao.find(empty.getId()).isEmpty());

            // 7. Livres
            Book added = bookService.addBook("Nouveau " + n, "Auteur", "N-" + n, categoryId);
            books.add(added);
            check("Livre ajouté", added.getId() != null);
            check("Recherche par titre", bookService.searchBooks("nouveau " + n).size() == 1);
            checkRefused("ISBN en double", () -> bookService.addBook("A", "B", "N-" + n, categoryId));
            checkRefused("Titre vide", () -> bookService.addBook("", "B", "X-" + n, categoryId));
            checkRefused("Livre avec prêts non supprimé", () -> bookService.deleteBook(first));
            bookService.deleteBook(added.getId());
            check("Livre sans prêt supprimé", bookDao.find(added.getId()).isEmpty());

            // 8. Membres
            String email = "new" + n + "@mail.com";
            Member other = memberService.register("Nouveau", email, "0600000001", "secret", Role.MEMBER);
            extraMemberId = other.getId();
            check("Connexion réussie", memberService.login(email, "secret").getId().equals(other.getId()));
            checkRefused("Mauvais mot de passe", () -> memberService.login(email, "faux"));
            checkRefused("Email en double", () -> memberService.register("A", email, "", "x", Role.MEMBER));
            checkRefused("Email invalide", () -> memberService.register("A", "abc", "", "x", Role.MEMBER));
            checkRefused("Membre avec prêts non supprimé", () -> memberService.deleteMember(memberId));
            memberService.deleteMember(other.getId());
            check("Membre sans prêt supprimé", memberDao.find(other.getId()).isEmpty());

        } catch (Exception e) {
            failed++;
            e.printStackTrace();
        } finally {
            // On supprime les données de test (les prêts d'abord)
            try {
                loanIds.forEach(loanDao::delete);
                books.forEach(book -> bookDao.delete(book.getId()));
                if (member.getId() != null) memberDao.delete(member.getId());
                if (extraMemberId != null) memberDao.delete(extraMemberId);
                if (category.getId() != null) categoryDao.delete(category.getId());
            } catch (Exception e) {
                System.err.println("Nettoyage incomplet : " + e.getMessage());
            }
            System.out.println("\nRésultat : " + passed + " OK, " + failed + " ÉCHEC");
            HibernateUtil.shutdown();
        }
    }

    private static void check(String name, boolean ok) {
        if (ok) passed++;
        else failed++;
        System.out.println((ok ? "[OK]    " : "[ÉCHEC] ") + name);
    }

    // Le test réussit si le service refuse l'action
    private static void checkRefused(String name, Runnable action) {
        try {
            action.run();
            check(name, false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            check(name + " (" + e.getMessage() + ")", true);
        }
    }
}
*/
