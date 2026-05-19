/**
 * Représente une notification pour le membre ou l'admin.
 */
public class Notification {

    public enum Type {
        FACTURE_IMPAYEE,       // 💰 Facture en attente
        RESERVATION_BIENTOT,   // 📅 Réservation dans moins de 24h
        RESERVATION_CONFIRMEE, // ✅ Réservation confirmée
        DEMANDE_ACCEPTEE,      // ✅ Demande de réservation acceptée
        DEMANDE_REFUSEE,       // ❌ Demande de réservation refusée
        NOUVELLE_DEMANDE       // 🔔 Nouvelle demande (côté admin)
    }

    private String message;
    private Type   type;

    public Notification(String message, Type type) {
        this.message = message;
        this.type    = type;
    }

    public String getMessage() { return message; }
    public Type   getType()    { return type; }
}
