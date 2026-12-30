package com.bibliotheque.Services;

import com.bibliotheque.dao.LoanDao;
import com.bibliotheque.dao.MemberDao;
import com.bibliotheque.entity.Member;
import com.bibliotheque.entity.Role;

import java.util.List;

// Règles des membres
public class MemberService {

    private final MemberDao memberDao = new MemberDao();
    private final LoanDao loanDao = new LoanDao();

    public Member register(String fullName, String email, String phone, String password, Role role) {
        if (isEmpty(fullName) || isEmpty(email) || isEmpty(password)) {
            throw new IllegalArgumentException("Nom, email et mot de passe sont obligatoires");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Email invalide");
        }
        if (memberDao.findByEmail(email.trim()).isPresent()) {
            throw new IllegalStateException("Cet email est déjà utilisé");
        }
        Member member = new Member(fullName.trim(), email.trim(), phone, password, role);
        memberDao.persist(member);
        return member;
    }

    // Même message dans les deux cas, pour ne pas révéler si l'email existe
    public Member login(String email, String password) {
        return memberDao.findByEmail(email)
                .filter(member -> member.getPassword().equals(password))
                .orElseThrow(() -> new IllegalArgumentException("Email ou mot de passe incorrect"));
    }

    public List<Member> listMembers() {
        return memberDao.findAll();
    }

    // Un membre qui a un historique de prêts ne peut pas être supprimé
    public void deleteMember(Long id) {
        if (!loanDao.findByMember(id).isEmpty()) {
            throw new IllegalStateException("Ce membre a des prêts, suppression impossible");
        }
        if (!memberDao.delete(id)) {
            throw new IllegalArgumentException("Membre introuvable : " + id);
        }
    }

    private boolean isEmpty(String text) {
        return text == null || text.isBlank();
    }
}
