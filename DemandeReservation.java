import java.sql.Timestamp;

public class DemandeReservation {

    public enum Statut { EN_ATTENTE, ACCEPTEE, REFUSEE }

    private int       id;
    private int       idMembre;
    private String    type;           // "Bureau" ou "Salle"
    private Integer   idBureau;
    private Integer   idSalleReunion;
    private Timestamp dateDebut;
    private Timestamp dateFin;
    private Statut    statut;
    private Timestamp dateCreation;

    public DemandeReservation(int id, int idMembre, String type,
                              Integer idBureau, Integer idSalleReunion,
                              Timestamp dateDebut, Timestamp dateFin,
                              Statut statut, Timestamp dateCreation) {
        this.id             = id;
        this.idMembre       = idMembre;
        this.type           = type;
        this.idBureau       = idBureau;
        this.idSalleReunion = idSalleReunion;
        this.dateDebut      = dateDebut;
        this.dateFin        = dateFin;
        this.statut         = statut;
        this.dateCreation   = dateCreation;
    }

    public int       getId()             { return id; }
    public int       getIdMembre()       { return idMembre; }
    public String    getType()           { return type; }
    public Integer   getIdBureau()       { return idBureau; }
    public Integer   getIdSalleReunion() { return idSalleReunion; }
    public Timestamp getDateDebut()      { return dateDebut; }
    public Timestamp getDateFin()        { return dateFin; }
    public Statut    getStatut()         { return statut; }
    public Timestamp getDateCreation()   { return dateCreation; }
    public void      setStatut(Statut s) { this.statut = s; }
}
