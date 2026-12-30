# Gestion de bibliothèque

Cette application JavaFX permet de gérer les livres, les catégories et les adhérents, puis d’enregistrer les emprunts et les retours dans SQL Server.

## Préparer la base de données

Installez un JDK 21 et Maven. Dans SQL Server, créez la base si elle n’existe pas encore.

```sql
CREATE DATABASE Bibliotheque;
```

Le compte utilisé doit pouvoir créer et mettre à jour les tables. Hibernate prépare le schéma au démarrage.

## Lancer l’interface

Sous Windows 64 bits, l’application utilise votre session Windows pour ouvrir la base `Bibliotheque` sur l’instance locale `.\SQLEXPRESS`. JDBC utilise son port TCP 1433. Aucun mot de passe n’est nécessaire.

Dans IntelliJ IDEA, rechargez le projet Maven, sélectionnez **Main**, puis cliquez sur **Exécuter**. Maven copie la DLL d’authentification Microsoft à la racine du projet. Pour lancer `Main.java` directement avec ce même répertoire de travail après un nouveau clonage, exécutez d’abord `mvn process-resources`.

Depuis un terminal, exécutez la commande suivante dans le dossier contenant `pom.xml`.

```powershell
mvn -Pwindows-auth javafx:run
```

## Enregistrer un premier prêt

1. Dans **Catégories**, créez une catégorie.
2. Dans **Livres**, ajoutez un titre avec son auteur, son ISBN et sa catégorie.
3. Dans **Adhérents**, inscrivez la personne qui emprunte le livre.
4. Dans **Prêts**, sélectionnez l’adhérent et le livre, puis cliquez sur **Emprunter**. Pour enregistrer le retour, sélectionnez le prêt et cliquez sur **Rendre le livre sélectionné**.
