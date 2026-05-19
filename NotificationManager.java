import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Génère les notifications :
 *  Membre :
 *   1. 💰 Facture(s) EN_ATTENTE
 *   2. 📅 Réservation dans moins de 24h
 *   3. ✅ Réservation(s) confirmée(s) (créées aujourd'hui)
 *   4. ✅ Demande(s) de réservation acceptée(s)
 *   5. ❌ Demande(s) de réservation refusée(s)
 *
 *  Admin :
 *   6. 🔔 Nouvelle(s) demande(s) EN_ATTENTE
 */
public class NotificationManager {

    private final ReservationDAO        resDAO    = new ReservationDAO();
    private final FactureDAO            facDAO    = new FactureDAO();
    private final DemandeReservationDAO demandeDAO = new DemandeReservationDAO();
    private final MembreDAO             membreDAO = new MembreDAO();
    private final BureauDAO             bureauDAO = new BureauDAO();
    private final SalleDeReunionDAO     salleDAO  = new SalleDeReunionDAO();

    // ── Notifications MEMBRE ──────────────────────────────────
    public List<Notification> getNotifications(Membre membre) {

        List<Notification> list = new ArrayList<>();

        List<Reservation>        reservations = resDAO.getReservationsParMembre(membre.getId());
        List<Facture>            factures     = facDAO.getToutesFactures();
        List<DemandeReservation> demandes     = demandeDAO.getDemandesByMembre(membre.getId());

        Set<Integer> resIds = reservations.stream()
                .map(Reservation::getId)
                .collect(Collectors.toSet());

        Instant now = Instant.now();

        // 1. Factures EN_ATTENTE
        for (Facture f : factures) {
            if (resIds.contains(f.getIdReservation())
                    && "EN_ATTENTE".equals(f.getStatut())) {
                list.add(new Notification(
                    "\uD83D\uDCB0 Facture #" + f.getId() + " non payée : " + f.getMontant() + " DT",
                    Notification.Type.FACTURE_IMPAYEE
                ));
            }
        }

        // 2. Réservation dans moins de 24h
        for (Reservation r : reservations) {
            Instant debut  = r.getDateDebut().toInstant();
            long    heures = ChronoUnit.HOURS.between(now, debut);
            if (heures >= 0 && heures < 24) {
                list.add(new Notification(
                    "\uD83D\uDCC5 Rappel : réservation #" + r.getId()
                        + " commence le " + r.getDateDebut().toString().substring(0, 16),
                    Notification.Type.RESERVATION_BIENTOT
                ));
            }
        }

        // 3. Réservations créées aujourd'hui (confirmées)
        for (Reservation r : reservations) {
            Instant debut      = r.getDateDebut().toInstant();
            long    joursDepuis = ChronoUnit.DAYS.between(debut, now);
            if (joursDepuis == 0 && debut.isBefore(now)) {
                list.add(new Notification(
                    "\u2705 Réservation #" + r.getId() + " confirmée !",
                    Notification.Type.RESERVATION_CONFIRMEE
                ));
            }
        }

        // 4. Demandes ACCEPTÉES
        for (DemandeReservation d : demandes) {
            if (d.getStatut() == DemandeReservation.Statut.ACCEPTEE) {
                String espace = nomEspace(d);
                list.add(new Notification(
                    "\u2705 Demande #" + d.getId() + " acceptée — " + espace,
                    Notification.Type.DEMANDE_ACCEPTEE
                ));
            }
        }

        // 5. Demandes REFUSÉES
        for (DemandeReservation d : demandes) {
            if (d.getStatut() == DemandeReservation.Statut.REFUSEE) {
                String espace = nomEspace(d);
                list.add(new Notification(
                    "\u274C Demande #" + d.getId() + " refusée — " + espace,
                    Notification.Type.DEMANDE_REFUSEE
                ));
            }
        }

        return list;
    }

    // ── Notifications ADMIN ───────────────────────────────────
    public List<Notification> getNotificationsAdmin() {
        List<Notification>       list     = new ArrayList<>();
        List<DemandeReservation> demandes = demandeDAO.getDemandesEnAttente();
        List<Membre>             membres  = membreDAO.getAll();

        for (DemandeReservation d : demandes) {
            String nomMembre = membres.stream()
                    .filter(m -> m.getId() == d.getIdMembre())
                    .map(m -> m.getNom() + " " + m.getPrenom())
                    .findFirst().orElse("Membre #" + d.getIdMembre());

            String espace = nomEspace(d);

            list.add(new Notification(
                "\uD83D\uDD14 " + nomMembre + " veut réserver " + espace
                    + " (" + d.getDateDebut().toString().substring(0, 10) + ")",
                Notification.Type.NOUVELLE_DEMANDE
            ));
        }
        return list;
    }

    // ── Helper : résoudre le nom de l'espace ──────────────────
    private String nomEspace(DemandeReservation d) {
        if ("Bureau".equalsIgnoreCase(d.getType()) && d.getIdBureau() != null) {
            return bureauDAO.getTousLesBureaux().stream()
                    .filter(b -> b.getId() == d.getIdBureau())
                    .map(Bureau::getNom)
                    .findFirst().orElse("Bureau #" + d.getIdBureau());
        } else if ("Salle".equalsIgnoreCase(d.getType()) && d.getIdSalleReunion() != null) {
            return salleDAO.getToutesLesSalles().stream()
                    .filter(s -> s.getId() == d.getIdSalleReunion())
                    .map(SalleDeReunion::getNom)
                    .findFirst().orElse("Salle #" + d.getIdSalleReunion());
        }
        return d.getType();
    }
}
