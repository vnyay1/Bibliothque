package com.bibliotheque.ui;

import com.bibliotheque.Services.*;
import com.bibliotheque.dao.LoanDao;
import com.bibliotheque.entity.*;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

final class LoansController extends ScreenController {
    private final LoanService service = new LoanService();
    private final BookService bookService = new BookService();
    private final MemberService memberService = new MemberService();
    private final LoanDao loanDao = new LoanDao();
    private final ComboBox<Member> members = choice("Adhérent", m -> m.getFullName() + " · " + m.getEmail());
    private final ComboBox<Book> books = choice("Livre disponible", b -> b.getTitle() + " · " + b.getIsbn());
    private final ListView<Loan> loans = list(l -> l.getBook().getTitle() + " — " + l.getMember().getFullName()
            + "   À rendre le " + l.getDueDate());

    LoansController() {
        super("Prêts en cours");
        loans.setId("activeLoans");
        body.getChildren().addAll(new FlowPane(8, 8, members, books, button("Emprunter", this::borrow)),
                loans, button("Rendre le livre sélectionné", this::returnBook));
    }

    private void borrow() {
        Member member = required(members.getValue(), "un adhérent");
        Book book = required(books.getValue(), "un livre");
        Loan loan = service.borrowBook(member.getId(), book.getId());
        refresh();
        message.setText("Prêt enregistré. Retour prévu le " + loan.getDueDate() + ".");
    }

    private void returnBook() {
        Loan selected = required(loans.getSelectionModel().getSelectedItem(), "un prêt");
        Loan returned = service.returnBook(selected.getId());
        refresh();
        message.setText("Retour enregistré. Pénalité : " + returned.getLateFee() + " DH.");
    }

    void refresh() {
        members.setValue(null);
        books.setValue(null);
        members.getItems().setAll(memberService.listMembers());
        books.getItems().setAll(bookService.listBooks().stream().filter(Book::isAvailable).toList());
        loans.getItems().setAll(loanDao.findActive());
    }
}
