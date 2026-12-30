# Repository Guidelines

## Project structure

This Java 21 Maven project manages library records in SQL Server through Hibernate. Application code lives under `src/main/java/com/bibliotheque/`. Place persistent models such as `Book` and `Loan` in `entity/`, database operations in `dao/`, and borrowing and return rules in `Services/`. Preserve the capital S in that package name. The `utils/` package contains `HibernateUtil`, and `Main.java` runs database-backed checks.

## Build and local development

Use JDK 21 and run Maven from the directory containing `pom.xml`.

- `mvn compile` compiles the application.
- `mvn package` builds the project JAR under `target/`.
- To run the checks locally, create a disposable SQL Server database named `Bibliotheque`. Set the connection details in `src/main/resources/hibernate.properties`, import the Maven project into IntelliJ IDEA, and run `com.bibliotheque.Main`. Keep local credentials out of commits.

## Coding style

Use four spaces per indentation level and place opening braces on the declaration line. Use PascalCase for classes and lower camel case for fields and methods. Follow the existing domain-based names, such as `BookDao` and `BookService`. The Maven build has no configured formatter or linter.

## Testing

`mvn test` runs Maven's test phase. The project currently has no dedicated test framework or coverage threshold. Run `Main` separately and check its pass and fail counts. It writes sample records, so use the disposable database. When changing a lending rule, exercise both an accepted loan and a request the service should reject.

## Commits and pull requests

The Git history uses brief English and French subjects without a consistent prefix. Use a specific, action-oriented subject such as `Validate loan return dates`. In a pull request, describe the behavior change, link any related issue, and report the build or database checks you ran. Call out changes to entity mappings that affect the SQL Server schema.