package com.example.util;

import com.example.model.Reservation;
import com.example.model.Salle;
import com.example.model.Utilisateur;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.time.LocalDateTime;

public class DataInitializer {

    private final EntityManager em;

    public DataInitializer(EntityManager em) {
        this.em = em;
    }

    public void initData() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Utilisateur user1 = new Utilisateur("Alice Dupont", "alice.dupont@example.com");
            Utilisateur user2 = new Utilisateur("Bob Martin", "bob.martin@example.com");
            Utilisateur user3 = new Utilisateur("Claire Bernard", "claire.bernard@example.com");
            em.persist(user1);
            em.persist(user2);
            em.persist(user3);

            Salle salle1 = new Salle("Salle A", 20);
            salle1.setDescription("Salle de réunion équipée d'un vidéoprojecteur");
            Salle salle2 = new Salle("Salle B", 10);
            salle2.setDescription("Petite salle pour entretiens et points d'équipe");
            Salle salle3 = new Salle("Amphithéâtre", 100);
            salle3.setDescription("Grand amphithéâtre pour conférences");
            em.persist(salle1);
            em.persist(salle2);
            em.persist(salle3);

            LocalDateTime now = LocalDateTime.now();

            Reservation res1 = new Reservation(user1, salle1, now.plusDays(1), now.plusDays(1).plusHours(2));
            Reservation res2 = new Reservation(user2, salle2, now.plusDays(2), now.plusDays(2).plusHours(1));
            Reservation res3 = new Reservation(user3, salle3, now.plusDays(3), now.plusDays(3).plusHours(3));
            em.persist(res1);
            em.persist(res2);
            em.persist(res3);

            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
}
