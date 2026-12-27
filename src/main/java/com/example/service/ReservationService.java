package com.example.service;

import com.example.model.Reservation;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.OptimisticLockException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

public class ReservationService {

    private static final Logger LOGGER = Logger.getLogger(ReservationService.class.getName());
    private final EntityManager em;

    public ReservationService(EntityManager em) {
        this.em = em;
    }

    public Reservation createReservation(Reservation reservation) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (hasConflict(reservation.getSalle().getId(), reservation.getDateDebut(), reservation.getDateFin())) {
                throw new IllegalStateException("Conflit de réservation : la salle est déjà réservée sur ce créneau.");
            }
            em.persist(reservation);
            tx.commit();
            LOGGER.info("Création de la réservation réussie pour utilisateur : " + reservation.getUtilisateur().getEmail());
            return reservation;
        } catch (OptimisticLockException ole) {
            if (tx.isActive()) tx.rollback();
            LOGGER.warning("Conflit de verrouillage optimiste lors de la création de la réservation : " + ole.getMessage());
            throw ole;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.severe("Erreur lors de la création de la réservation : " + e.getMessage());
            throw e;
        }
    }

    public boolean hasConflict(Long salleId, LocalDateTime dateDebut, LocalDateTime dateFin) {
        String jpql = "SELECT COUNT(r) FROM Reservation r WHERE r.salle.id = :salleId " +
                      "AND r.dateDebut < :dateFin AND r.dateFin > :dateDebut";
        Long count = em.createQuery(jpql, Long.class)
                .setParameter("salleId", salleId)
                .setParameter("dateDebut", dateDebut)
                .setParameter("dateFin", dateFin)
                .getSingleResult();
        return count > 0;
    }

    public List<Reservation> findBySalleNomJpql(String nomSalle, LocalDateTime afterDate) {
        String jpql = "SELECT r FROM Reservation r WHERE r.salle.nom = :nomSalle AND r.dateDebut > :date";
        return em.createQuery(jpql, Reservation.class)
                .setParameter("nomSalle", nomSalle)
                .setParameter("date", afterDate)
                .getResultList();
    }

    public List<Reservation> findBySalleNomCriteria(String nomSalle, LocalDateTime afterDate) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Reservation> cq = cb.createQuery(Reservation.class);
        Root<Reservation> root = cq.from(Reservation.class);
        Predicate predicate = cb.and(
                cb.equal(root.get("salle").get("nom"), nomSalle),
                cb.greaterThan(root.get("dateDebut"), afterDate)
        );
        cq.select(root).where(predicate);
        return em.createQuery(cq).getResultList();
    }

    public void deleteReservation(Long id) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Reservation reservation = em.find(Reservation.class, id);
            if (reservation != null) {
                em.remove(reservation);
                LOGGER.info("Réservation supprimée : id=" + id);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.severe("Erreur lors de la suppression de la réservation : " + e.getMessage());
            throw e;
        }
    }
}
