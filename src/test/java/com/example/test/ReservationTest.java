package com.example.test;

import com.example.model.Reservation;
import com.example.model.Salle;
import com.example.model.Utilisateur;
import com.example.service.ReservationService;
import org.junit.jupiter.api.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationTest {

    private static EntityManagerFactory emf;
    private EntityManager em;
    private ReservationService service;

    @BeforeAll
    public static void init() {
        emf = Persistence.createEntityManagerFactory("ReservationPU");
    }

    @BeforeEach
    public void setUp() {
        em = emf.createEntityManager();
        service = new ReservationService(em);
    }

    @AfterEach
    public void tearDown() {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }

    @AfterAll
    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    @Test
    public void testCreateAndQueryReservation() {
        em.getTransaction().begin();
        Utilisateur user = new Utilisateur("Test User", "test.user." + System.nanoTime() + "@example.com");
        em.persist(user);

        Salle salle = new Salle("Salle Test " + System.nanoTime(), 15);
        em.persist(salle);
        em.getTransaction().commit();

        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = start.plusHours(2);
        Reservation reservation = new Reservation(user, salle, start, end);

        Reservation created = service.createReservation(reservation);
        Assertions.assertNotNull(created.getId());

        List<Reservation> jpqlResults = service.findBySalleNomJpql(salle.getNom(), LocalDateTime.now());
        Assertions.assertEquals(1, jpqlResults.size());

        List<Reservation> criteriaResults = service.findBySalleNomCriteria(salle.getNom(), LocalDateTime.now());
        Assertions.assertEquals(1, criteriaResults.size());

        service.deleteReservation(created.getId());
        Assertions.assertNull(em.find(Reservation.class, created.getId()));
    }

    @Test
    public void testReservationConflictThrowsException() {
        em.getTransaction().begin();
        Utilisateur user = new Utilisateur("Conflict User", "conflict." + System.nanoTime() + "@example.com");
        em.persist(user);

        Salle salle = new Salle("Salle Conflit " + System.nanoTime(), 10);
        em.persist(salle);
        em.getTransaction().commit();

        LocalDateTime start = LocalDateTime.now().plusDays(5);
        LocalDateTime end = start.plusHours(2);

        service.createReservation(new Reservation(user, salle, start, end));

        Reservation overlapping = new Reservation(user, salle, start.plusMinutes(30), end.plusMinutes(30));
        Assertions.assertThrows(IllegalStateException.class, () -> service.createReservation(overlapping));
    }
}
