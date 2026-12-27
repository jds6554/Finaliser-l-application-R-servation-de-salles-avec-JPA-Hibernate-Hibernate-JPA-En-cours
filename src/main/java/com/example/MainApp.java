package com.example;

import com.example.model.Reservation;
import com.example.service.ReservationService;
import com.example.util.DataInitializer;
import com.example.util.MigrationExecutor;
import com.example.util.PerformanceReport;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainApp {

    private static final Logger LOGGER = Logger.getLogger(MainApp.class.getName());

    public static void main(String[] args) {
        EntityManagerFactory emf = null;
        EntityManager em = null;

        try {
            emf = Persistence.createEntityManagerFactory("ReservationPU");
            em = emf.createEntityManager();

            // Exécuter la migration SQL
            MigrationExecutor migrationExecutor = new MigrationExecutor(
                    "jdbc:h2:mem:reservation;DB_CLOSE_DELAY=-1",
                    "sa",
                    ""
            );
            migrationExecutor.executeMigration("db/migration/v2_0_add_description.sql");

            // Initialiser les données réalistes
            DataInitializer initializer = new DataInitializer(em);
            initializer.initData();

            // Tester les requêtes JPQL et Criteria API
            ReservationService service = new ReservationService(em);
            List<Reservation> jpqlResults = service.findBySalleNomJpql("Salle A", LocalDateTime.now());
            LOGGER.info("Résultats JPQL pour Salle A : " + jpqlResults.size());

            List<Reservation> criteriaResults = service.findBySalleNomCriteria("Salle A", LocalDateTime.now());
            LOGGER.info("Résultats Criteria API pour Salle A : " + criteriaResults.size());

            // Générer le rapport de performance
            PerformanceReport report = new PerformanceReport(em);
            report.printReport();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur dans MainApp", e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        }
    }
}
