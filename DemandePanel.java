import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Panel admin : liste toutes les demandes de réservation des membres.
 * Permet d'accepter ou refuser chaque demande EN_ATTENTE.
 * À enregistrer dans AdminUI : registerPanel(SEC_DEMANDES, new DemandePanel(this));
 */
public class DemandePanel extends JPanel {

    private final AdminUI              ui;
    private final DemandeReservationDAO dao      = new DemandeReservationDAO();
    private final MembreDAO            membreDao = new MembreDAO();
    private final BureauDAO            bureauDao = new BureauDAO();
    private final SalleDeReunionDAO    salleDao  = new SalleDeReunionDAO();

    private DefaultTableModel model;
    private JTable            table;
    private JLabel            lblEnAttente;

    // ── Couleurs alignées avec AdminUI ───────────────────────
    private final Color GREEN  = new Color(22,  163, 74);
    private final Color RED    = new Color(220, 38,  38);
    private final Color ORANGE = new Color(249, 115, 22);
    private final Color BLUE   = new Color(37,  99,  235);
    private final Color L_BG   = new Color(249, 250, 251);
    private final Color L_WHITE  = Color.WHITE;
    private final Color L_BORDER = new Color(229, 231, 235);
    private final Color L_TEXT   = new Color(17,  24,  39);
    private final Color L_SUBTEXT= new Color(107, 114, 128);
    private final Color L_SEL    = new Color(219, 234, 254);
    private final Color L_ROW_ALT= new Color(249, 250, 251);

    public DemandePanel(AdminUI ui) {
        this.ui = ui;
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        build();
        load();
    }

    // ── Construction de l'UI ─────────────────────────────────
    private void build() {
        removeAll();

        // Stat card
        lblEnAttente = new JLabel("0");
        JPanel stats = new JPanel(new GridLayout(1, 1, 0, 0));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        stats.setMaximumSize(new Dimension(240, 80));

        JPanel statCard = makeStatCard("Demandes en attente", lblEnAttente, ORANGE);
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statsRow.setOpaque(false);
        statsRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        statsRow.add(statCard);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JButton btnAccept = makeBtn("✅ Accepter", GREEN);
        JButton btnRefuse = makeBtn("❌ Refuser",  RED);
        JButton btnRefresh= makeBtn("🔄 Actualiser", BLUE);

        toolbar.add(btnAccept);
        toolbar.add(btnRefuse);
        toolbar.add(btnRefresh);

        btnAccept.addActionListener(e  -> accepter());
        btnRefuse.addActionListener(e  -> refuser());
        btnRefresh.addActionListener(e -> load());

        // Table
        String[] cols = {"ID", "Membre", "Type", "Espace", "Date début", "Date fin", "Statut", "Reçue le"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(L_WHITE);
        table.setSelectionBackground(L_SEL);
        table.setSelectionForeground(L_TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 11));
        th.setBackground(L_BG);
        th.setForeground(L_SUBTEXT);
        th.setPreferredSize(new Dimension(0, 38));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, L_BORDER));

        // Renderer — colore la colonne Statut
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(col == 1 || col == 3 ? LEFT : CENTER);
                setBackground(sel ? L_SEL : (row % 2 == 0 ? L_WHITE : L_ROW_ALT));
                setForeground(L_TEXT);

                if (col == 6 && val != null) { // colonne Statut
                    String s = val.toString();
                    if (s.contains("ATTENTE"))  { setForeground(ORANGE); setFont(new Font("Segoe UI", Font.BOLD, 12)); }
                    else if (s.contains("ACCEPT")) { setForeground(GREEN); setFont(new Font("Segoe UI", Font.BOLD, 12)); }
                    else if (s.contains("REFUS"))  { setForeground(RED);   setFont(new Font("Segoe UI", Font.BOLD, 12)); }
                }
                return this;
            }
        });

        // Largeurs colonnes
        int[] widths = {40, 130, 70, 130, 130, 130, 90, 130};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(L_BORDER));
        scroll.getViewport().setBackground(L_WHITE);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(scroll,  BorderLayout.CENTER);

        add(statsRow, BorderLayout.NORTH);
        add(center,   BorderLayout.CENTER);
    }

    // ── Chargement des données ────────────────────────────────
    public void load() {
        model.setRowCount(0);

        List<DemandeReservation> demandes = dao.getToutesDemandes();
        List<Membre>             membres  = membreDao.getAll();
        List<Bureau>             bureaux  = bureauDao.getTousLesBureaux();
        List<SalleDeReunion>     salles   = salleDao.getToutesLesSalles();

        long enAttente = demandes.stream()
                .filter(d -> d.getStatut() == DemandeReservation.Statut.EN_ATTENTE)
                .count();
        lblEnAttente.setText(String.valueOf(enAttente));

        for (DemandeReservation d : demandes) {

            String nomMembre = membres.stream()
                    .filter(m -> m.getId() == d.getIdMembre())
                    .map(m -> m.getNom() + " " + m.getPrenom())
                    .findFirst().orElse("Membre #" + d.getIdMembre());

            String nomEspace;
            if ("Bureau".equalsIgnoreCase(d.getType()) && d.getIdBureau() != null) {
                nomEspace = bureaux.stream()
                        .filter(b -> b.getId() == d.getIdBureau())
                        .map(Bureau::getNom)
                        .findFirst().orElse("Bureau #" + d.getIdBureau());
            } else if ("Salle".equalsIgnoreCase(d.getType()) && d.getIdSalleReunion() != null) {
                nomEspace = salles.stream()
                        .filter(s -> s.getId() == d.getIdSalleReunion())
                        .map(SalleDeReunion::getNom)
                        .findFirst().orElse("Salle #" + d.getIdSalleReunion());
            } else {
                nomEspace = "-";
            }

            String statutLabel = switch (d.getStatut()) {
                case EN_ATTENTE -> "⏳ EN ATTENTE";
                case ACCEPTEE   -> "✅ ACCEPTÉE";
                case REFUSEE    -> "❌ REFUSÉE";
            };

            model.addRow(new Object[]{
                d.getId(),
                nomMembre,
                d.getType(),
                nomEspace,
                d.getDateDebut().toString().substring(0, 16),
                d.getDateFin().toString().substring(0, 16),
                statutLabel,
                d.getDateCreation().toString().substring(0, 16)
            });
        }
    }

    // ── Actions ───────────────────────────────────────────────
    private void accepter() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Sélectionnez une demande à accepter."); return; }

        String statut = model.getValueAt(row, 6).toString();
        if (!statut.contains("ATTENTE")) {
            showInfo("Cette demande a déjà été traitée."); return;
        }

        int id = (int) model.getValueAt(row, 0);

        // Récupérer la demande pour créer la réservation
        List<DemandeReservation> demandes = dao.getToutesDemandes();
        DemandeReservation d = demandes.stream()
                .filter(x -> x.getId() == id).findFirst().orElse(null);
        if (d == null) return;

        // 1. Accepter la demande
        dao.accepter(id);

        // 2. Créer automatiquement la réservation correspondante
        ReservationDAO resDAO = new ReservationDAO();
        Reservation r = new Reservation(
            0,
            d.getDateDebut(), d.getDateFin(),
            d.getType(),
            d.getIdMembre(),
            d.getIdSalleReunion(),
            d.getIdBureau()
        );
        resDAO.ajouterReservation(r);

        JOptionPane.showMessageDialog(this,
            "Demande acceptée ✅\nLa réservation a été créée automatiquement.",
            "Succès", JOptionPane.INFORMATION_MESSAGE);
        load();
    }

    private void refuser() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Sélectionnez une demande à refuser."); return; }

        String statut = model.getValueAt(row, 6).toString();
        if (!statut.contains("ATTENTE")) {
            showInfo("Cette demande a déjà été traitée."); return;
        }

        int id = (int) model.getValueAt(row, 0);
        dao.refuser(id);

        JOptionPane.showMessageDialog(this,
            "Demande refusée ❌",
            "Refus", JOptionPane.INFORMATION_MESSAGE);
        load();
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── UI Helpers ────────────────────────────────────────────
    private JPanel makeStatCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 6));
        card.setBackground(L_WHITE);
        card.setPreferredSize(new Dimension(220, 72));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(L_BORDER),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(L_SUBTEXT);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);
        card.add(lbl); card.add(valueLabel);
        return card;
    }

    private JButton makeBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }
}
