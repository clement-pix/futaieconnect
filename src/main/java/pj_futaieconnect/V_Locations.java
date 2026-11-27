/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package pj_futaieconnect;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author mussetc
 */
public class V_Locations extends javax.swing.JDialog {

    private LinkedHashMap<Integer, M_Etudiant> lesEtudiants;
    private M_Etudiant unEtudiant;
    private LinkedHashMap<String, M_Chambre> lesChambres;
    private M_Chambre uneChambre;
    private LinkedHashMap<Integer, M_Location> lesLocations;
    private M_Location uneLocation;
    private LinkedHashMap<Integer, M_Categorie> lesCategs;
    private M_Categorie uneCateg;

    private C_FutaieConnect leControl;

    private String codeChambre, nomPrenom, prenom, nom;
    private int uneCle, ligneSelect;
    private char mode;
    private final java.util.List<Integer> lesClesLocations = new java.util.ArrayList<>();
    private final java.util.List<Integer> lesClesEtudiants = new java.util.ArrayList<>();

    /** Retrouve la réservation sélectionnée par son identifiant, pas par le nom affiché. */
    private M_Location locationSelectionnee() {
        int row = tb_Locations.getSelectedRow();
        if (row < 0) return null;
        return lesLocations.get(lesClesLocations.get(tb_Locations.convertRowIndexToModel(row)));
    }

    private void remplirListes() {
        cb_num_chambre.removeAllItems();
        lesChambres.keySet().forEach(cb_num_chambre::addItem);
        cb_etudiants.removeAllItems();
        lesClesEtudiants.clear();
        for (var student : lesEtudiants.entrySet()) {
            lesClesEtudiants.add(student.getKey());
            cb_etudiants.addItem(student.getValue().getNom() + " " + student.getValue().getPrenom()
                    + " (n° " + student.getKey() + ")");
        }
    }

    public void afficher(LinkedHashMap<Integer, M_Location> lesLocations,
            LinkedHashMap<String, M_Chambre> lesChambres,
            LinkedHashMap<Integer, M_Categorie> lesCategs,
            LinkedHashMap<Integer, M_Etudiant> lesEtudiants) {

        this.lesLocations = lesLocations;
        this.lesChambres = lesChambres;
        this.lesCategs = lesCategs;
        this.lesEtudiants = lesEtudiants;

        pn_AM_Locations.setVisible(false);
        pn_CMS_Locations.setVisible(true);

        DefaultTableModel model = (DefaultTableModel) tb_Locations.getModel();
        model.setRowCount(0);
        lesClesLocations.clear();

        for (Integer idLocation : lesLocations.keySet()) {
            uneLocation = lesLocations.get(idLocation);
            codeChambre = uneLocation.getCodeChambre();
            int idEtud = uneLocation.getIdEtudiant();

            unEtudiant = lesEtudiants.get(idEtud);
            if (unEtudiant != null) {
                lesClesLocations.add(idLocation);
                model.addRow(new Object[]{
                    codeChambre,
                    unEtudiant.getPrenom(),
                    unEtudiant.getNom()

                });
            }
        }

        SwingLayout.open(this);
    }

    /**
     * Creates new form V_Locations
     */
    public V_Locations(java.awt.Frame parent, boolean modal, C_FutaieConnect leControl) {
        super(parent, modal);
        this.leControl = leControl;
        initComponents();
        setTitle("Gestion des locations");
        SwingLayout.equalButtons(bt_Ajouter, bt_modifier, bt_Supprimer, bt_details);
        SwingLayout.equalButtons(bt_enregistrer, bt_Annuler);
        installerRechercheEtDisponibilites();
        SwingLayout.stack(this, 740, false, pn_CMS_Locations, pn_AM_Locations);
    }

    private void installerRechercheEtDisponibilites() {
        var ed_RechercheLocation = new javax.swing.JTextField(18);
        var lb_RechercheLocation = new javax.swing.JLabel("Rechercher :");
        lb_RechercheLocation.setLabelFor(ed_RechercheLocation);
        var bt_Disponibilites = new javax.swing.JButton("Places disponibles");
        bt_Disponibilites.addActionListener(event -> afficherDisponibilites());
        var pn_BarreRecherche = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 8, 4));
        pn_BarreRecherche.add(lb_RechercheLocation);
        pn_BarreRecherche.add(ed_RechercheLocation);
        pn_BarreRecherche.add(bt_Disponibilites);

        var pn_ListeLocations = new javax.swing.JPanel(new java.awt.BorderLayout(0, 8));
        pn_ListeLocations.add(pn_BarreRecherche, java.awt.BorderLayout.NORTH);
        pn_ListeLocations.add(pn_CMS_Locations, java.awt.BorderLayout.CENTER);
        pn_CMS_Locations = pn_ListeLocations;

        var tri_tb_Locations = new javax.swing.table.TableRowSorter<>(tb_Locations.getModel());
        tb_Locations.setRowSorter(tri_tb_Locations);
        ed_RechercheLocation.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filtrer() {
                String texte = ed_RechercheLocation.getText().trim();
                tri_tb_Locations.setRowFilter(texte.isEmpty() ? null : javax.swing.RowFilter.regexFilter(
                        "(?iu)" + java.util.regex.Pattern.quote(texte)));
            }
            public void insertUpdate(javax.swing.event.DocumentEvent event) { filtrer(); }
            public void removeUpdate(javax.swing.event.DocumentEvent event) { filtrer(); }
            public void changedUpdate(javax.swing.event.DocumentEvent event) { filtrer(); }
        });
    }

    /** Demande une période et affiche les places libres et les tarifs de chaque chambre. */
    private void afficherDisponibilites() {
        LocalDate[] dates = saisirPeriode(null);
        if (dates == null) return;
        try {
            var places = leControl.placesDisponibles(dates[0], dates[1]);
            var dm_tb_Disponibilites = new DefaultTableModel(new String[]{"Chambre", "Catégorie", "Capacité", "Places libres", "Tarif"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            var euros = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.FRANCE);
            places.forEach((chambre, libres) -> {
                var info = lesChambres.get(chambre);
                var categorie = info == null ? null : lesCategs.get(info.getIdCategorie());
                dm_tb_Disponibilites.addRow(new Object[]{chambre, categorie == null ? "—" : categorie.getDescriptif(),
                        categorie == null ? "—" : categorie.getCapaciteMax(), libres,
                        categorie == null ? "—" : euros.format(categorie.getPrix())});
            });
            var tb_Disponibilites = new javax.swing.JTable(dm_tb_Disponibilites);
            tb_Disponibilites.setPreferredScrollableViewportSize(new java.awt.Dimension(575, 260));
            tb_Disponibilites.getColumnModel().getColumn(1).setPreferredWidth(165);
            var pn_Disponibilites = new javax.swing.JPanel(new java.awt.BorderLayout(0, 6));
            pn_Disponibilites.add(new javax.swing.JLabel("Places libres sur toute la période choisie :"), java.awt.BorderLayout.NORTH);
            pn_Disponibilites.add(new javax.swing.JScrollPane(tb_Disponibilites), java.awt.BorderLayout.CENTER);
            JOptionPane.showMessageDialog(this, pn_Disponibilites, "Disponibilités des chambres", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException ex) {
            Logger.getLogger(V_Locations.class.getName()).log(Level.WARNING, "Lecture des disponibilités", ex);
            JOptionPane.showMessageDialog(this, "Impossible de lire les disponibilités.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pn_CMS_Locations = new javax.swing.JPanel();
        bt_modifier = new javax.swing.JButton();
        bt_Supprimer = new javax.swing.JButton();
        bt_Ajouter = new javax.swing.JButton();
        sp_tb_Locations = new javax.swing.JScrollPane();
        tb_Locations = new javax.swing.JTable();
        bt_details = new javax.swing.JButton();
        pn_AM_Locations = new javax.swing.JPanel();
        lb_titre = new javax.swing.JLabel();
        lb_num_chambre = new javax.swing.JLabel();
        lb_etudiants = new javax.swing.JLabel();
        bt_enregistrer = new javax.swing.JButton();
        bt_Annuler = new javax.swing.JButton();
        cb_num_chambre = new javax.swing.JComboBox<>();
        cb_etudiants = new javax.swing.JComboBox<>();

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

        tb_Locations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null}
            },
            new String [] {
                "Chambres", "Prénom", "Nom"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        sp_tb_Locations.setViewportView(tb_Locations);

        bt_details.setText("Détails");
        bt_details.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_detailsActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pn_CMS_LocationsLayout = new javax.swing.GroupLayout(pn_CMS_Locations);
        pn_CMS_Locations.setLayout(pn_CMS_LocationsLayout);
        pn_CMS_LocationsLayout.setHorizontalGroup(
            pn_CMS_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_CMS_LocationsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sp_tb_Locations, javax.swing.GroupLayout.PREFERRED_SIZE, 342, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addGroup(pn_CMS_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(bt_Supprimer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bt_modifier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bt_Ajouter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bt_details, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        pn_CMS_LocationsLayout.setVerticalGroup(
            pn_CMS_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_CMS_LocationsLayout.createSequentialGroup()
                .addGroup(pn_CMS_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pn_CMS_LocationsLayout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(bt_details)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bt_modifier)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bt_Supprimer)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bt_Ajouter))
                    .addGroup(pn_CMS_LocationsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(sp_tb_Locations, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pn_AM_Locations.setToolTipText("");
        pn_AM_Locations.setName(""); // NOI18N

        lb_titre.setText("Titre :");

        lb_num_chambre.setText("Numéro de chambre :");

        lb_etudiants.setText("Etudiant :");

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

        javax.swing.GroupLayout pn_AM_LocationsLayout = new javax.swing.GroupLayout(pn_AM_Locations);
        pn_AM_Locations.setLayout(pn_AM_LocationsLayout);
        pn_AM_LocationsLayout.setHorizontalGroup(
            pn_AM_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_AM_LocationsLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(pn_AM_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lb_etudiants)
                    .addComponent(lb_num_chambre))
                .addGap(18, 18, 18)
                .addGroup(pn_AM_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_titre, javax.swing.GroupLayout.DEFAULT_SIZE, 234, Short.MAX_VALUE)
                    .addGroup(pn_AM_LocationsLayout.createSequentialGroup()
                        .addComponent(bt_enregistrer)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 67, Short.MAX_VALUE)
                        .addComponent(bt_Annuler))
                    .addComponent(cb_num_chambre, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cb_etudiants, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(125, Short.MAX_VALUE))
        );
        pn_AM_LocationsLayout.setVerticalGroup(
            pn_AM_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_AM_LocationsLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(lb_titre, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pn_AM_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_num_chambre)
                    .addComponent(cb_num_chambre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_AM_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_etudiants)
                    .addComponent(cb_etudiants, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_AM_LocationsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(bt_enregistrer)
                    .addComponent(bt_Annuler))
                .addContainerGap(79, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pn_CMS_Locations, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pn_AM_Locations, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pn_CMS_Locations, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pn_AM_Locations, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void bt_modifierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_modifierActionPerformed
        // Vérifier si une ligne est sélectionnée
        ligneSelect = tb_Locations.getSelectedRow();

        if (ligneSelect == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ligne à modifier", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }
        var location = locationSelectionnee();
        if (location == null) return;
        mode = 'M';
        uneCle = location.getIdLocation();
        pn_AM_Locations.setVisible(true);
        pn_CMS_Locations.setVisible(false);
        lb_titre.setText("Modification de la location :");
        remplirListes();
        cb_num_chambre.setSelectedItem(location.getCodeChambre());
        cb_etudiants.setSelectedIndex(lesClesEtudiants.indexOf(location.getIdEtudiant()));
        cb_etudiants.setEnabled(false);
    }//GEN-LAST:event_bt_modifierActionPerformed

    private void bt_SupprimerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_SupprimerActionPerformed

        ligneSelect = tb_Locations.getSelectedRow();

        if (ligneSelect == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ligne à supprimer.", "Avertissement", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmation = javax.swing.JOptionPane.showConfirmDialog(this, "Confirmer la suppression de cette location ?", "Confirmation", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirmation != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        var location = locationSelectionnee();
        if (location == null) return;
        try {
            leControl.supprimer_Location(location.getIdLocation());
            JOptionPane.showMessageDialog(this, "Location supprimée.");
        } catch (SQLException ex) {
            Logger.getLogger(V_Locations.class.getName()).log(Level.WARNING, "Suppression de la location", ex);
            JOptionPane.showMessageDialog(this, "Impossible de supprimer la location.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_bt_SupprimerActionPerformed

    private void bt_AjouterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_AjouterActionPerformed

        mode = 'A'; // Mode Ajout
        pn_AM_Locations.setVisible(true);
        pn_CMS_Locations.setVisible(false);
        lb_titre.setText("Ajouter une location :");

        remplirListes();
        cb_etudiants.setEnabled(true);
    }//GEN-LAST:event_bt_AjouterActionPerformed

    private void bt_enregistrerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_enregistrerActionPerformed

        // Récupérer les valeurs sélectionnées dans les comboBox
        String codeChambre = (String) cb_num_chambre.getSelectedItem();
        if (codeChambre == null || codeChambre.isBlank()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une chambre.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int choice = cb_etudiants.getSelectedIndex();
        if (choice < 0 || choice >= lesClesEtudiants.size()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un étudiant.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int idEtud = lesClesEtudiants.get(choice);
        if (mode != 'A' && mode != 'M') return;
        var previous = mode == 'M' ? lesLocations.get(uneCle) : null;
        var dates = saisirPeriode(previous);
        if (dates == null) return;
        try {
            if (mode == 'A') {
                leControl.ajout_Location(dates[0], dates[1], codeChambre, idEtud);
            } else {
                leControl.modif_Location(uneCle, dates[0], dates[1], codeChambre, idEtud);
            }
        } catch (M_Location.InvalidBooking ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Location non enregistrée", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (SQLException ex) {
            Logger.getLogger(V_Locations.class.getName()).log(Level.SEVERE, "Enregistrement de la location", ex);
            JOptionPane.showMessageDialog(this, "Impossible d’enregistrer la location.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, mode == 'A' ? "Location ajoutée." : "Location modifiée.");

        // Réinitialiser l'affichage : cacher le panneau de saisie et afficher le panneau principal
        pn_AM_Locations.setVisible(false);
        pn_CMS_Locations.setVisible(true);

    }//GEN-LAST:event_bt_enregistrerActionPerformed

    private LocalDate[] saisirPeriode(M_Location previous) {
        var format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(java.time.format.ResolverStyle.STRICT);
        LocalDate today = LocalDate.now();
        var ed_DateDebut = new javax.swing.JTextField(format.format(previous == null ? today : previous.getDateDebut()), 10);
        var ed_DateFin = new javax.swing.JTextField(format.format(previous == null ? today : previous.getDateFin()), 10);
        var pn_Periode = new javax.swing.JPanel(new java.awt.GridLayout(2, 2, 8, 6));
        var lb_DateDebut = new javax.swing.JLabel("Début (JJ/MM/AAAA) :");
        var lb_DateFin = new javax.swing.JLabel("Fin (JJ/MM/AAAA) :");
        lb_DateDebut.setLabelFor(ed_DateDebut);
        lb_DateFin.setLabelFor(ed_DateFin);
        pn_Periode.add(lb_DateDebut);
        pn_Periode.add(ed_DateDebut);
        pn_Periode.add(lb_DateFin);
        pn_Periode.add(ed_DateFin);
        while (JOptionPane.showConfirmDialog(this, pn_Periode, "Période de location",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                var first = LocalDate.parse(ed_DateDebut.getText().trim(), format);
                var last = LocalDate.parse(ed_DateFin.getText().trim(), format);
                if (!last.isBefore(first)) return new LocalDate[]{first, last};
                JOptionPane.showMessageDialog(this, "La date de fin précède la date de début.");
            } catch (java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Saisis deux dates valides au format JJ/MM/AAAA.");
            }
        }
        return null;
    }

    private void bt_AnnulerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_AnnulerActionPerformed

        pn_AM_Locations.setVisible(false);
        pn_CMS_Locations.setVisible(true);
    }//GEN-LAST:event_bt_AnnulerActionPerformed

    private void bt_detailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_detailsActionPerformed

        // Vérifier si une ligne est sélectionnée
        int selectedRow = tb_Locations.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ligne pour afficher les détails.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        var location = locationSelectionnee();
        if (location == null) return;
        var student = lesEtudiants.get(location.getIdEtudiant());
        String details = "Chambre : " + location.getCodeChambre()
                + "\nÉtudiant : " + (student == null ? "Non disponible" : student.getPrenom() + " " + student.getNom())
                + "\nDate de début : " + location.getDateDebut()
                + "\nDate de fin : " + location.getDateFin();
        JOptionPane.showMessageDialog(this, details, "Détails de la location", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_bt_detailsActionPerformed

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
            java.util.logging.Logger.getLogger(V_Locations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(V_Locations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(V_Locations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(V_Locations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                V_Locations dialog = new V_Locations(new javax.swing.JFrame(), true, null);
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
    private javax.swing.JButton bt_details;
    private javax.swing.JButton bt_enregistrer;
    private javax.swing.JButton bt_modifier;
    private javax.swing.JComboBox<String> cb_etudiants;
    private javax.swing.JComboBox<String> cb_num_chambre;
    private javax.swing.JScrollPane sp_tb_Locations;
    private javax.swing.JLabel lb_etudiants;
    private javax.swing.JLabel lb_num_chambre;
    private javax.swing.JLabel lb_titre;
    private javax.swing.JPanel pn_AM_Locations;
    private javax.swing.JPanel pn_CMS_Locations;
    private javax.swing.JTable tb_Locations;
    // End of variables declaration//GEN-END:variables
}
