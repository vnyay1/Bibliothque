package com.bibliotheque.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loan_date", nullable = false)
    private LocalDate loanDate;
    //Date d'emprunt

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    //Date limite de retour

    @Column(name = "return_date")
    private LocalDate returnDate;
    // Date réelle du retour

    @Column(name = "late_fee")
    private double lateFee;
    //Pénalité de retard

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    //plusieurs prêts pour un adhérent
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    //Plusieurs prêts peuvent concerner le même livre, mais à des dates différentes
    private Book book;

    public Loan(Member member, Book book, LocalDate loanDate, LocalDate dueDate) {
        this.member = member;
        this.book = book;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
    }

    @Override
    public String toString() {
        return "Loan{" +
                "id=" + id +
                ", loanDate=" + loanDate +
                ", dueDate=" + dueDate +
                ", returnDate=" + returnDate +
                ", lateFee=" + lateFee +
                '}';
    }
}
