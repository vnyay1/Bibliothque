package com.bibliotheque.Services;

import com.bibliotheque.dao.BookDao;
import com.bibliotheque.dao.LoanDao;
import com.bibliotheque.dao.MemberDao;
import com.bibliotheque.entity.Book;
import com.bibliotheque.entity.Loan;
import com.bibliotheque.entity.Member;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Règles du prêt et du retour. La base de données est gérée par les DAO.
public class LoanService {

    // Règles (à modifier ici si besoin)
    public static final int LOAN_DAYS = 14;        // durée d'un prêt
    public static final int MAX_ACTIVE_LOANS = 3;  // prêts en cours par adhérent
    public static final double FEE_PER_DAY = 2.0;  // pénalité par jour de retard (DH)

    private final LoanDao loanDao = new LoanDao();
    private final BookDao bookDao = new BookDao();
    private final MemberDao memberDao = new MemberDao();

    // ===================== PRÊT =====================

    public Loan borrowBook(Long memberId, Long bookId) {
        Member member = memberDao.find(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Adhérent introuvable : " + memberId));
        Book book = bookDao.find(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Livre introuvable : " + bookId));

        if (!book.isAvailable()) {
            throw new IllegalStateException("Ce livre est déjà emprunté");
        }
        if (loanDao.countActiveByMember(member) >= MAX_ACTIVE_LOANS) {
            throw new IllegalStateException("Limite de " + MAX_ACTIVE_LOANS + " prêts atteinte");
        }
        if (hasOverdueLoan(memberId)) {
            throw new IllegalStateException("L'adhérent a un livre en retard");
        }

        LocalDate today = LocalDate.now();
        Loan loan = new Loan(member, book, today, today.plusDays(LOAN_DAYS));
        loanDao.persistWithBook(loan); // enregistre le prêt et rend le livre indisponible
        return loan;
    }

    // ===================== RETOUR =====================

    public Loan returnBook(Long loanId) {
        Loan loan = loanDao.find(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Prêt introuvable : " + loanId));

        if (loan.getReturnDate() != null) {
            throw new IllegalStateException("Ce livre a déjà été rendu");
        }

        LocalDate today = LocalDate.now();
        loan.setReturnDate(today);
        loan.setLateFee(calculateLateFee(loan.getDueDate(), today));
        loan.getBook().setAvailable(true);

        return loanDao.updateWithBook(loan);
    }

    // ===================== OUTILS =====================

    // 0 si le livre est rendu à temps, sinon jours de retard x tarif
    public double calculateLateFee(LocalDate dueDate, LocalDate returnDate) {
        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
        return daysLate > 0 ? daysLate * FEE_PER_DAY : 0;
    }

    private boolean hasOverdueLoan(Long memberId) {
        return loanDao.findOverdue(LocalDate.now()).stream()
                .anyMatch(loan -> loan.getMember().getId().equals(memberId));
    }
}
