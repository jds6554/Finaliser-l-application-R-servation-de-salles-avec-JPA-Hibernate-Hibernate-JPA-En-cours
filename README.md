# Finaliser l'application Réservation de Salles avec JPA / Hibernate

Application JEE de réservation de salles réalisée avec **JPA 2.2**, **Hibernate 5.6**, **Ehcache 3 (JCache L2)**, **H2 Database** et **JUnit 5** (sans frameworks externes tels que Spring).

## Fonctionnalités implémentées

- **Modèle de données JPA** (`com.example.model`) :
  - `Utilisateur`, `Salle`, `Reservation`
  - Verrouillage optimiste avec `@Version`
  - Relations `FetchType.LAZY` et contraintes d'intégrité (`nullable = false`, `unique = true`)
- **Cache de second niveau** :
  - Configuration JCache / Ehcache 3 dans `persistence.xml` (`ReservationPU`)
  - `@Cacheable` et `@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)` sur les entités
- **Jeu de données & Migration SQL** (`com.example.util`) :
  - `DataInitializer` : initialisation d'utilisateurs, salles et réservations avec dates dynamiques
  - `MigrationExecutor` : exécution automatique du script `db/migration/v2_0_add_description.sql` via JDBC
- **Service métier & Requêtes** (`com.example.service.ReservationService`) :
  - Requêtes paramétrées **JPQL** et **Criteria API**
  - Détection de conflits de créneaux horaires
  - Gestion transactionnelle `RESOURCE_LOCAL` et `OptimisticLockException`
  - Journalisation standard JEE via `java.util.logging.Logger`
- **Rapport de performance** (`com.example.util.PerformanceReport`) :
  - Collecte et affichage des statistiques Hibernate (`hibernate.generate_statistics=true`)
- **Tests fonctionnels** (`com.example.test.ReservationTest`) :
  - Tests JUnit 5 couvrant création, requêtes JPQL/Criteria, suppression et conflits de réservation

## Prérequis

- JDK 11 ou supérieur
- Maven 3.6+

## Exécution

```bash
# Lancer les tests unitaires et fonctionnels
mvn test

# Compiler et exécuter l'application principale
mvn compile exec:java -Dexec.mainClass="com.example.MainApp"
```
