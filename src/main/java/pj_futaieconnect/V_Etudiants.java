/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package pj_futaieconnect;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JRadioButton;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author mussetc
 */
public class V_Etudiants extends javax.swing.JDialog {

    private LinkedHashMap<Integer, M_Etudiant> lesEtudiants;
    private M_Etudiant unEtudiant;
    private DefaultTableModel dm_tb_Etudiants;
    private int ligne, ligneSelect;
    private int uneCle;
    private char mode, codeRegime;
    private LinkedHashMap<String, M_Classe> lesClasses;
    private M_Classe uneClasse;
    private Object[] lesClesClasse;
    private LinkedHashMap<String, M_Regime> lesRegimes;
    private M_Regime unRegime;
    private C_FutaieConnect leControl;
    private String nom, prenom, mail, telephone, ville, codePostal, codeClasse, codeAs;
    private LocalDate dateNaissance;
    private boolean depuisClasse;

    private void genererBoutonsRegime() {
        // Nettoyer l'ancien affichage
        pn_Regimes.removeAll();

        // Vider le ButtonGroup avant de le remplir à nouveau
        rg_regime1 = new javax.swing.ButtonGroup();

        // Parcourir les régimes disponibles en BDD
        for (String key : lesRegimes.keySet()) {
            M_Regime regime = lesRegimes.get(key);

            // Créer un bouton radio pour chaque régime
            JRadioButton rb = new JRadioButton(regime.getLibelle());

            // Définir l’action command (le code du régime pour l’identifier facilement)
            rb.setActionCommand(regime.getCodeRegime());

            // Ajouter le bouton radio au ButtonGroup
            rg_regime1.add(rb);

            // Ajouter le bouton radio au panneau d’affichage
            pn_Regimes.add(rb);

            rb.addActionListener(new ActionListener() {
                @Override
                //Méthode exécutée lorsque l'utilisateur sélectionne le bouton radio                                                                                                                               
                public void actionPerformed(ActionEvent e) {
                    //Traitement à faire, ici affichage de l'idEtat correspondant au bouton radio sélectionné                                                                                                      
                    //en passant par l'utilisation de la propriété name.                                                                                                                                           
                    System.out.println("Sélectionné : " + rb.getActionCommand());
                    codeRegime = rb.getActionCommand().charAt(0);
                }
            });
        }
        // Rafraîchir l’affichage
        pn_Regimes.revalidate();
        pn_Regimes.repaint();
    }

    public void afficher(LinkedHashMap<Integer, M_Etudiant> lesEtudiants, LinkedHashMap<String, M_Classe> lesClasses,
                         LinkedHashMap<String, M_Regime> lesRegimes, String classePreselectionnee, String annee) throws SQLException {
        this.lesEtudiants = lesEtudiants;
        this.lesClasses = lesClasses;
        this.lesRegimes = lesRegimes;
        chargerListe(lesEtudiants);

        pn_Regimes.setLayout(new BoxLayout(pn_Regimes, BoxLayout.Y_AXIS));

        cb_codeClasse.removeAllItems();
        for (String uneCle : lesClasses.keySet()) {
            uneClasse = lesClasses.get(uneCle);
            cb_codeClasse.addItem(uneClasse.getLibelle());
        }

        cb_codeClasse.setSelectedIndex(-1);

        lesClesClasse = lesClasses.keySet().toArray();

        genererBoutonsRegime();

        pn_CMS_Etudiants.setVisible(true);

        pn_AM_Etudiants.setVisible(false);
        cb_codeClasse.setEnabled(true);
        depuisClasse = classePreselectionnee != null;
        if (classePreselectionnee != null) {
            M_Classe classe = lesClasses.get(classePreselectionnee);
            if (classe == null || !classe.getCodeAs().equals(annee)) {
                throw new M_Classe.ClasseInvalide("Cette classe n’est pas disponible dans le formulaire étudiant.");
            }
            bt_AjouterActionPerformed(null);
            cb_codeClasse.setSelectedIndex(java.util.Arrays.asList(lesClesClasse).indexOf(classePreselectionnee));
            cb_codeClasse.setEnabled(false);
        }
        SwingLayout.open(this);
    }

    /**
     * Creates new form V_Etudiants
     */
    public V_Etudiants(java.awt.Frame parent, boolean modal, C_FutaieConnect leControleur) {
        super(parent, modal);
        this.leControl = leControleur;
        initComponents();
        setTitle("Gestion des étudiants");
        SwingLayout.equalButtons(bt_Ajouter, bt_modifier, bt_Supprimer);
        SwingLayout.equalButtons(bt_enregistrer, bt_Annuler);
        installerFiltres();
        SwingLayout.stack(this, 740, false, pn_CMS_Etudiants, pn_AM_Etudiants);

    }

    private final javax.swing.JTextField ed_RechercheEtudiant = new javax.swing.JTextField(14);
    private final javax.swing.JComboBox<String> cb_FiltreClasse = new javax.swing.JComboBox<>();
    private final javax.swing.JLabel lb_CompteurEtudiants = new javax.swing.JLabel();
    private javax.swing.table.TableRowSorter<DefaultTableModel> tri_tb_Etudiants;

    private void installerFiltres() {
        tri_tb_Etudiants = new javax.swing.table.TableRowSorter<>((DefaultTableModel) tb_Etudiants.getModel());
        tb_Etudiants.setRowSorter(tri_tb_Etudiants);
        cb_FiltreClasse.addItem("Toutes les classes");
        cb_FiltreClasse.addActionListener(event -> filtrerEtudiants());
        ed_RechercheEtudiant.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent event) { filtrerEtudiants(); }
            public void removeUpdate(javax.swing.event.DocumentEvent event) { filtrerEtudiants(); }
            public void changedUpdate(javax.swing.event.DocumentEvent event) { filtrerEtudiants(); }
        });
        var pn_BarreRecherche = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 8, 4));
        var lb_Recherche = new javax.swing.JLabel("Rechercher :");
        lb_Recherche.setLabelFor(ed_RechercheEtudiant);
        var lb_Classe = new javax.swing.JLabel("Classe :");
        lb_Classe.setLabelFor(cb_FiltreClasse);
        pn_BarreRecherche.add(lb_Recherche);
        pn_BarreRecherche.add(ed_RechercheEtudiant);
        pn_BarreRecherche.add(lb_Classe);
        pn_BarreRecherche.add(cb_FiltreClasse);
        pn_BarreRecherche.add(lb_CompteurEtudiants);
        var pn_Actions = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 8, 0));
        var bt_Effectifs = new javax.swing.JButton("Effectifs par classe");
        bt_Effectifs.addActionListener(event -> afficherEffectifs());
        var bt_ReinitialiserFiltres = new javax.swing.JButton("Réinitialiser les filtres");
        bt_ReinitialiserFiltres.addActionListener(event -> {
            ed_RechercheEtudiant.setText("");
            cb_FiltreClasse.setSelectedIndex(0);
        });
        pn_Actions.add(bt_Effectifs);
        pn_Actions.add(bt_ReinitialiserFiltres);
        var pn_Filtres = new javax.swing.JPanel();
        pn_Filtres.setLayout(new javax.swing.BoxLayout(pn_Filtres, javax.swing.BoxLayout.Y_AXIS));
        pn_Filtres.add(pn_BarreRecherche);
        pn_Filtres.add(pn_Actions);

        tb_Etudiants.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2
                        && tb_Etudiants.rowAtPoint(event.getPoint()) >= 0) bt_modifier.doClick();
            }
        });
        var pn_ListeEtudiants = new javax.swing.JPanel(new java.awt.BorderLayout(0, 8));
        pn_ListeEtudiants.add(pn_Filtres, java.awt.BorderLayout.NORTH);
        pn_ListeEtudiants.add(pn_CMS_Etudiants, java.awt.BorderLayout.CENTER);
        pn_CMS_Etudiants = pn_ListeEtudiants;
    }

    private void afficherEffectifs() {
        var dm_tb_Effectifs = modeleEffectifs(lesEtudiants);
        var tb_Effectifs = new javax.swing.JTable(dm_tb_Effectifs);
        tb_Effectifs.setAutoCreateRowSorter(true);
        tb_Effectifs.setPreferredScrollableViewportSize(new java.awt.Dimension(400, 240));
        var pn_Effectifs = new javax.swing.JPanel(new java.awt.BorderLayout(0, 8));
        pn_Effectifs.add(new javax.swing.JLabel("Total : " + lesEtudiants.size() + " étudiants (toutes classes)"),
                java.awt.BorderLayout.NORTH);
        pn_Effectifs.add(new javax.swing.JScrollPane(tb_Effectifs), java.awt.BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, pn_Effectifs, "Effectifs par classe", JOptionPane.PLAIN_MESSAGE);
    }

    static DefaultTableModel modeleEffectifs(java.util.Map<Integer, M_Etudiant> etudiants) {
        var model = new DefaultTableModel(new String[]{"Classe", "Année scolaire", "Étudiants"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) { return column == 2 ? Integer.class : String.class; }
        };
        var effectifs = new java.util.TreeMap<String, java.util.Map<String, Integer>>();
        for (var etudiant : etudiants.values()) {
            var annees = effectifs.computeIfAbsent(etudiant.getCodeClasse(), code -> new java.util.TreeMap<>());
            annees.merge(etudiant.getCodeAs(), 1, Integer::sum);
        }
        effectifs.forEach((classe, annees) -> annees.forEach((annee, nombre) ->
                model.addRow(new Object[]{classe, annee, nombre})));
        return model;
    }

    /** Remplit le modèle du tableau avant de réappliquer la recherche et le filtre. */
    void chargerListe(LinkedHashMap<Integer, M_Etudiant> etudiants) {
        String classeSelectionnee = (String) cb_FiltreClasse.getSelectedItem();
        dm_tb_Etudiants = (DefaultTableModel) tb_Etudiants.getModel();
        dm_tb_Etudiants.setRowCount(0);
        var classes = new java.util.TreeSet<String>();
        for (var etudiant : etudiants.values()) {
            dm_tb_Etudiants.addRow(new Object[]{etudiant.getIdEtudiant(), etudiant.getNom(),
                    etudiant.getPrenom(), etudiant.getCodeClasse()});
            classes.add(etudiant.getCodeClasse());
        }
        cb_FiltreClasse.removeAllItems();
        cb_FiltreClasse.addItem("Toutes les classes");
        classes.forEach(cb_FiltreClasse::addItem);
        cb_FiltreClasse.setSelectedItem(classes.contains(classeSelectionnee == null ? "" : classeSelectionnee)
                ? classeSelectionnee : "Toutes les classes");
        filtrerEtudiants();
    }

    private void filtrerEtudiants() {
        String recherche = ed_RechercheEtudiant.getText().strip().toLowerCase(java.util.Locale.ROOT);
        String[] mots = recherche.split("\\s+");
        String classe = cb_FiltreClasse.getSelectedIndex() > 0 ? (String) cb_FiltreClasse.getSelectedItem() : null;
        tri_tb_Etudiants.setRowFilter(new javax.swing.RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> ligne) {
                if (classe != null && !classe.equals(ligne.getStringValue(3))) return false;
                String texte = (ligne.getStringValue(0) + " " + ligne.getStringValue(1) + " "
                        + ligne.getStringValue(2)).toLowerCase(java.util.Locale.ROOT);
                for (String mot : mots) if (!texte.contains(mot)) return false;
                return true;
            }
        });
        lb_CompteurEtudiants.setText(tb_Etudiants.getRowCount() + " / " + tb_Etudiants.getModel().getRowCount() + " étudiants");
    }

    /** Convertit la ligne affichée en ligne du modèle, même après un tri ou un filtre. */
    int idEtudiantSelectionne() {
        int ligne = tb_Etudiants.getSelectedRow();
        if (ligne < 0) return -1;
        return (Integer) tb_Etudiants.getModel().getValueAt(tb_Etudiants.convertRowIndexToModel(ligne), 0);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        rg_regime = new javax.swing.ButtonGroup();
        rg_regime1 = new javax.swing.ButtonGroup();
        pn_CMS_Etudiants = new javax.swing.JPanel();
        bt_modifier = new javax.swing.JButton();
        bt_Supprimer = new javax.swing.JButton();
        bt_Ajouter = new javax.swing.JButton();
        sp_tb_Etudiants = new javax.swing.JScrollPane();
        tb_Etudiants = new javax.swing.JTable();
        pn_AM_Etudiants = new javax.swing.JPanel();
        lb_titre = new javax.swing.JLabel();
        lb_nom = new javax.swing.JLabel();
        ed_nom = new javax.swing.JTextField();
        ed_prenom = new javax.swing.JTextField();
        lb_prenom = new javax.swing.JLabel();
        lb_dateNaissance = new javax.swing.JLabel();
        bt_enregistrer = new javax.swing.JButton();
        bt_Annuler = new javax.swing.JButton();
        ed_telephone = new javax.swing.JTextField();
        ed_mail = new javax.swing.JTextField();
        ed_codePostal = new javax.swing.JTextField();
        lb_telephone = new javax.swing.JLabel();
        lb_mail = new javax.swing.JLabel();
        lb_codePostal = new javax.swing.JLabel();
        ed_ville = new javax.swing.JTextField();
        lb_ville = new javax.swing.JLabel();
        cb_codeClasse = new javax.swing.JComboBox<>();
        lb_codeClasse = new javax.swing.JLabel();
        dch_dateNaissance = new com.toedter.calendar.JDateChooser();
        pn_Regimes = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        bt_modifier.setText("Modifier");
        bt_modifier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_modifierActionPerformed(evt);
            }
        });

        bt_Supprimer.setText("Supprimer");
        bt_Supprimer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_SupprimerActionPerformed(evt);
            }
        });

        bt_Ajouter.setText("Ajouter");
        bt_Ajouter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_AjouterActionPerformed(evt);
            }
        });

        tb_Etudiants.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null}
            },
            new String [] {
                "id", "nom", "prenom", "classe"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        sp_tb_Etudiants.setViewportView(tb_Etudiants);

        javax.swing.GroupLayout pn_CMS_EtudiantsLayout = new javax.swing.GroupLayout(pn_CMS_Etudiants);
        pn_CMS_Etudiants.setLayout(pn_CMS_EtudiantsLayout);
        pn_CMS_EtudiantsLayout.setHorizontalGroup(
            pn_CMS_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_CMS_EtudiantsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sp_tb_Etudiants, javax.swing.GroupLayout.PREFERRED_SIZE, 342, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addGroup(pn_CMS_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(bt_Supprimer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bt_modifier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bt_Ajouter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        pn_CMS_EtudiantsLayout.setVerticalGroup(
            pn_CMS_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_CMS_EtudiantsLayout.createSequentialGroup()
                .addGroup(pn_CMS_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pn_CMS_EtudiantsLayout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addComponent(bt_modifier)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bt_Supprimer)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bt_Ajouter))
                    .addGroup(pn_CMS_EtudiantsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(sp_tb_Etudiants, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pn_AM_Etudiants.setToolTipText("");
        pn_AM_Etudiants.setName(""); // NOI18N

        lb_titre.setText("Titre :");

        lb_nom.setText("Nom :");

        lb_prenom.setText("Prénom :");

        lb_dateNaissance.setText("Date de naissance :");

        bt_enregistrer.setText("Enregistrer");
        bt_enregistrer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_enregistrerActionPerformed(evt);
            }
        });

        bt_Annuler.setText("Annuler");
        bt_Annuler.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_AnnulerActionPerformed(evt);
            }
        });

        lb_telephone.setText("Télephone :");

        lb_mail.setText("Mail :");

        lb_codePostal.setText("Code Postal :");

        lb_ville.setText("Ville :");

        lb_codeClasse.setText("Code Classe :");

        dch_dateNaissance.setDateFormatString("dd/MMMM/yyyy");

        pn_Regimes.setBorder(javax.swing.BorderFactory.createTitledBorder("Régimes"));

        javax.swing.GroupLayout pn_RegimesLayout = new javax.swing.GroupLayout(pn_Regimes);
        pn_Regimes.setLayout(pn_RegimesLayout);
        pn_RegimesLayout.setHorizontalGroup(
            pn_RegimesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 87, Short.MAX_VALUE)
        );
        pn_RegimesLayout.setVerticalGroup(
            pn_RegimesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 58, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pn_AM_EtudiantsLayout = new javax.swing.GroupLayout(pn_AM_Etudiants);
        pn_AM_Etudiants.setLayout(pn_AM_EtudiantsLayout);
        pn_AM_EtudiantsLayout.setHorizontalGroup(
            pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_AM_EtudiantsLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lb_titre, javax.swing.GroupLayout.PREFERRED_SIZE, 312, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pn_AM_EtudiantsLayout.createSequentialGroup()
                            .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(lb_prenom)
                                .addComponent(lb_nom)
                                .addComponent(lb_dateNaissance)
                                .addComponent(lb_telephone)
                                .addComponent(lb_mail)
                                .addComponent(lb_codePostal))
                            .addGap(18, 18, 18)
                            .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(ed_prenom)
                                .addComponent(ed_nom)
                                .addComponent(ed_telephone, javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(ed_mail)
                                .addComponent(ed_codePostal)
                                .addComponent(dch_dateNaissance, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE))
                            .addGap(11, 11, 11))
                        .addGroup(pn_AM_EtudiantsLayout.createSequentialGroup()
                            .addGap(34, 34, 34)
                            .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(lb_ville)
                                .addComponent(lb_codeClasse))
                            .addGap(18, 18, 18)
                            .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(cb_codeClasse, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(ed_ville)
                                .addGroup(pn_AM_EtudiantsLayout.createSequentialGroup()
                                    .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(pn_Regimes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(pn_AM_EtudiantsLayout.createSequentialGroup()
                                            .addComponent(bt_enregistrer)
                                            .addGap(18, 18, 18)
                                            .addComponent(bt_Annuler)))
                                    .addGap(0, 50, Short.MAX_VALUE)))
                            .addGap(8, 8, 8))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pn_AM_EtudiantsLayout.setVerticalGroup(
            pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_AM_EtudiantsLayout.createSequentialGroup()
                .addComponent(lb_titre, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_nom)
                    .addComponent(ed_nom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_prenom)
                    .addComponent(ed_prenom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lb_dateNaissance)
                    .addComponent(dch_dateNaissance, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ed_telephone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_telephone))
                .addGap(16, 16, 16)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ed_mail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_mail))
                .addGap(18, 18, 18)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ed_codePostal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_codePostal))
                .addGap(18, 18, 18)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ed_ville, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_ville))
                .addGap(18, 18, 18)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_codeClasse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_codeClasse))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pn_Regimes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pn_AM_EtudiantsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(bt_enregistrer)
                    .addComponent(bt_Annuler))
                .addGap(86, 86, 86))
        );

        pn_Regimes.getAccessibleContext().setAccessibleName("");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(pn_AM_Etudiants, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pn_CMS_Etudiants, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(pn_CMS_Etudiants, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pn_AM_Etudiants, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void bt_modifierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_modifierActionPerformed

        ligneSelect = tb_Etudiants.getSelectedRow();

        if (ligneSelect == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ligne à modifier", "Erreur", JOptionPane.WARNING_MESSAGE);
        } else {
            mode = 'M';

            uneCle = idEtudiantSelectionne();
            unEtudiant = lesEtudiants.get(uneCle);
            cb_codeClasse.setEnabled(true);
            cb_codeClasse.setSelectedIndex(java.util.Arrays.asList(lesClesClasse).indexOf(unEtudiant.getCodeClasse()));

            pn_AM_Etudiants.setVisible(true);
            pn_CMS_Etudiants.setVisible(false);
            lb_titre.setText("Modification de l'étudiant : ");

            // Remplissage des champs
            ed_nom.setText(unEtudiant.getNom());
            ed_prenom.setText(unEtudiant.getPrenom());
            ed_telephone.setText(unEtudiant.getTelephone());
            ed_mail.setText(unEtudiant.getMail());
            ed_ville.setText(unEtudiant.getVille());

            // Gestion de la date de naissance avec JDateChooser
            LocalDate dateNaissance = unEtudiant.getDateNaissance();
            if (dateNaissance != null) {
                dch_dateNaissance.setDate(java.sql.Date.valueOf(dateNaissance)); // Convertir LocalDate en java.util.Date
            }

            ed_codePostal.setText(unEtudiant.getCodePostal());

            // ⚠ Ajout : Vérifier que le code régime est bien récupéré
            codeRegime = unEtudiant.getCodeRegime();
            String codeRegimeStr = Character.toString(codeRegime);  // Convertir en String
            // ⚠ Récupération du code régime
            String codeRegime = String.valueOf(unEtudiant.getCodeRegime());

            // Désélectionner tous les boutons radio avant d'afficher le bon
            rg_regime1.clearSelection();

            // Parcourir les boutons radio pour sélectionner le bon
            for (java.awt.Component comp : pn_Regimes.getComponents()) {
                if (comp instanceof JRadioButton) {
                    JRadioButton rb = (JRadioButton) comp;
                    if (rb.getActionCommand().equals(codeRegimeStr)) {
                        rb.setSelected(true);  // Sélectionne le bon bouton radio
                        break;
                    }
                }
            }
        }
    }//GEN-LAST:event_bt_modifierActionPerformed

    private void bt_AnnulerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_AnnulerActionPerformed
        if (depuisClasse) {
            dispose();
            return;
        }
        pn_AM_Etudiants.setVisible(false);
        pn_CMS_Etudiants.setVisible(true);
    }//GEN-LAST:event_bt_AnnulerActionPerformed

    private void bt_enregistrerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_enregistrerActionPerformed

        nom = ed_nom.getText();
        prenom = ed_prenom.getText();
        telephone = ed_telephone.getText();
        mail = ed_mail.getText();
        codePostal = ed_codePostal.getText();
        ville = ed_ville.getText();

        // Gestion de la classe sélectionnée
        int classeSelectionne = cb_codeClasse.getSelectedIndex();
        if (classeSelectionne < 0 || classeSelectionne >= lesClesClasse.length) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une classe.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        codeClasse = (String) lesClesClasse[classeSelectionne];

        // Gestion de la date de naissance avec JDateChooser
        java.util.Date dateUtil = dch_dateNaissance.getDate();
        if (dateUtil != null) {
            dateNaissance = dateUtil.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        } else {
            JOptionPane.showMessageDialog(this, "Veuillez saisir une date de naissance.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String codeAs = lesClasses.get(codeClasse).getCodeAs();
        
        var regime = rg_regime1.getSelection();
        if (regime == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un régime.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        codeRegime = regime.getActionCommand().charAt(0);
        switch (mode) {
            case 'M':
                try {
                    leControl.modif_Etudiant(uneCle, nom, prenom, dateNaissance, telephone, mail, codePostal, ville, codeClasse, codeAs, codeRegime);
                } catch (M_Classe.ClasseInvalide ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Étudiant non enregistré", JOptionPane.WARNING_MESSAGE);
                } catch (SQLException ex) {
                    Logger.getLogger(V_Etudiants.class.getName()).log(Level.SEVERE, null, ex);
                    JOptionPane.showMessageDialog(this, "Impossible de modifier l’étudiant.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
                break;
            case 'A':
                try {
                    boolean retournerAuxClasses = depuisClasse;
                    leControl.ajout_Etudiant(nom, prenom, dateNaissance, telephone, mail, codePostal, ville, codeClasse, codeAs, codeRegime);
                    if (retournerAuxClasses) dispose();
                } catch (M_Classe.ClasseInvalide ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Étudiant non enregistré", JOptionPane.WARNING_MESSAGE);
                } catch (SQLException ex) {
                    Logger.getLogger(V_Etudiants.class.getName()).log(Level.SEVERE, null, ex);
                    JOptionPane.showMessageDialog(this, "Impossible d’ajouter l’étudiant.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
                break;
        }


    }//GEN-LAST:event_bt_enregistrerActionPerformed

    private void bt_AjouterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_AjouterActionPerformed
        mode = 'A';
        cb_codeClasse.setEnabled(true);
        pn_AM_Etudiants.setVisible(true);
        pn_CMS_Etudiants.setVisible(false);

        lb_titre.setText("Ajouter un étudiant : ");

        // Réinitialisation des champs texte
        ed_nom.setText("");
        ed_prenom.setText("");
        ed_telephone.setText("");
        ed_mail.setText("");
        ed_codePostal.setText("");
        ed_ville.setText("");
        dch_dateNaissance.setDate(null);   // On vide la date de naissance

        // Sélectionner la première classe par défaut
        if (cb_codeClasse.getItemCount() > 0) {
            cb_codeClasse.setSelectedIndex(0);
        }

        rg_regime1.clearSelection();
    }//GEN-LAST:event_bt_AjouterActionPerformed

    private void bt_SupprimerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_SupprimerActionPerformed
        ligneSelect = tb_Etudiants.getSelectedRow();

        if (ligneSelect == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ligne à supprimer", "Erreur", JOptionPane.WARNING_MESSAGE);
        } else {
            int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer cette étudiant ?", "Confirmation", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    uneCle = idEtudiantSelectionne();
                    leControl.supprimer_Etudiant(uneCle);

                    JOptionPane.showMessageDialog(this, "Etudiant supprimée avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);
                } catch (SQLException ex) {
                    Logger.getLogger(V_Etudiants.class.getName()).log(Level.SEVERE, null, ex);
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression de l'etudiant", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }//GEN-LAST:event_bt_SupprimerActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(V_Etudiants.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(V_Etudiants.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(V_Etudiants.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(V_Etudiants.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                V_Etudiants dialog = new V_Etudiants(new javax.swing.JFrame(), true, null);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bt_Ajouter;
    private javax.swing.JButton bt_Annuler;
    private javax.swing.JButton bt_Supprimer;
    private javax.swing.JButton bt_enregistrer;
    private javax.swing.JButton bt_modifier;
    private javax.swing.JComboBox<String> cb_codeClasse;
    private com.toedter.calendar.JDateChooser dch_dateNaissance;
    private javax.swing.JTextField ed_codePostal;
    private javax.swing.JTextField ed_mail;
    private javax.swing.JTextField ed_nom;
    private javax.swing.JTextField ed_prenom;
    private javax.swing.JTextField ed_telephone;
    private javax.swing.JTextField ed_ville;
    private javax.swing.JLabel lb_codeClasse;
    private javax.swing.JLabel lb_codePostal;
    private javax.swing.JLabel lb_dateNaissance;
    private javax.swing.JLabel lb_mail;
    private javax.swing.JLabel lb_nom;
    private javax.swing.JLabel lb_prenom;
    private javax.swing.JLabel lb_telephone;
    private javax.swing.JLabel lb_titre;
    private javax.swing.JLabel lb_ville;
    private javax.swing.JPanel pn_AM_Etudiants;
    private javax.swing.JPanel pn_CMS_Etudiants;
    private javax.swing.JPanel pn_Regimes;
    private javax.swing.ButtonGroup rg_regime;
    private javax.swing.ButtonGroup rg_regime1;
    private javax.swing.JScrollPane sp_tb_Etudiants;
    private javax.swing.JTable tb_Etudiants;
    // End of variables declaration//GEN-END:variables
}
