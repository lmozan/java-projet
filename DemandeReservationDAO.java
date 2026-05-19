import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DemandeReservationDAO {

    // ── Créer une demande (membre) ────────────────────────────
    public void creerDemande(DemandeReservation d) {
        String sql = "INSERT INTO demande_reservation "
                   + "(idMembre, type, idBureau, idSalleReunion, dateDebut, dateFin) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, d.getIdMembre());
            ps.setString(2, d.getType());

            if (d.getIdBureau() != null) ps.setInt(3, d.getIdBureau());
            else                         ps.setNull(3, Types.INTEGER);

            if (d.getIdSalleReunion() != null) ps.setInt(4, d.getIdSalleReunion());
            else                               ps.setNull(4, Types.INTEGER);

            ps.setTimestamp(5, d.getDateDebut());
            ps.setTimestamp(6, d.getDateFin());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ── Toutes les demandes EN_ATTENTE (admin) ────────────────
    public List<DemandeReservation> getDemandesEnAttente() {
        return getByStatut("EN_ATTENTE");
    }

    // ── Toutes les demandes (admin — toutes sections) ─────────
    public List<DemandeReservation> getToutesDemandes() {
        List<DemandeReservation> list = new ArrayList<>();
        String sql = "SELECT * FROM demande_reservation ORDER BY dateCreation DESC";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ── Demandes d'un membre ──────────────────────────────────
    public List<DemandeReservation> getDemandesByMembre(int idMembre) {
        List<DemandeReservation> list = new ArrayList<>();
        String sql = "SELECT * FROM demande_reservation WHERE idMembre = ? ORDER BY dateCreation DESC";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMembre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ── Accepter une demande (admin) ──────────────────────────
    public void accepter(int id) {
        majStatut(id, "ACCEPTEE");
    }

    // ── Refuser une demande (admin) ───────────────────────────
    public void refuser(int id) {
        majStatut(id, "REFUSEE");
    }

    // ── Helpers ───────────────────────────────────────────────
    private void majStatut(int id, String statut) {
        String sql = "UPDATE demande_reservation SET statut = ? WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<DemandeReservation> getByStatut(String statut) {
        List<DemandeReservation> list = new ArrayList<>();
        String sql = "SELECT * FROM demande_reservation WHERE statut = ? ORDER BY dateCreation DESC";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private DemandeReservation map(ResultSet rs) throws SQLException {
        String statutStr = rs.getString("statut");
        DemandeReservation.Statut statut;
        try { statut = DemandeReservation.Statut.valueOf(statutStr); }
        catch (Exception e) { statut = DemandeReservation.Statut.EN_ATTENTE; }

        return new DemandeReservation(
            rs.getInt("id"),
            rs.getInt("idMembre"),
            rs.getString("type"),
            (Integer) rs.getObject("idBureau"),
            (Integer) rs.getObject("idSalleReunion"),
            rs.getTimestamp("dateDebut"),
            rs.getTimestamp("dateFin"),
            statut,
            rs.getTimestamp("dateCreation")
        );
    }
}
