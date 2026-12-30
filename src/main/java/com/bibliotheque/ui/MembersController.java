package com.bibliotheque.ui;

import com.bibliotheque.Services.MemberService;
import com.bibliotheque.entity.Member;
import com.bibliotheque.entity.Role;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

final class MembersController extends ScreenController {
    private final MemberService service = new MemberService();
    private final ListView<Member> members = list(m -> m.getFullName() + "   " + m.getEmail());
    private final TextField name = field("Nom complet");
    private final TextField email = field("Adresse e-mail");
    private final TextField phone = field("Téléphone");
    private final PasswordField password = new PasswordField();

    MembersController() {
        super("Adhérents");
        password.setPromptText("Mot de passe");
        body.getChildren().addAll(new FlowPane(8, 8, name, email, phone, password,
                button("Inscrire", this::register)), members,
                button("Supprimer l’adhérent sélectionné", this::delete));
    }

    private void register() {
        service.register(name.getText(), email.getText(), phone.getText(), password.getText(), Role.MEMBER);
        password.clear();
        name.clear();
        email.clear();
        phone.clear();
        refresh();
    }

    private void delete() {
        Member selected = required(members.getSelectionModel().getSelectedItem(), "un adhérent");
        service.deleteMember(selected.getId());
        refresh();
    }

    void refresh() {
        members.getItems().setAll(service.listMembers());
    }
}
