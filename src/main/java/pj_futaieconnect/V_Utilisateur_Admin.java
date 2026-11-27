/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package pj_futaieconnect;

import java.awt.Color;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author mussetc
 */
public class V_Utilisateur_Admin extends javax.swing.JDialog {

    private LinkedHashMap<Integer, M_Utilisateur> lesUtilisateurs;
    private M_Utilisateur unUtilisateurs;
    private DefaultTableModel dm_tb_Utilisateur;
    private int ligne, ligneSelect, uneCle;

    private C_FutaieConnect leControl;
    private LinkedHashMap<Integer, M_Role> lesRoles;
    private M_Role unRole;
    private Object[] lesClesRoles;
    private Boolean modif;

    public void afficher(LinkedHashMap<Integer, M_Utilisateur> lesUtilisateurs, LinkedHashMap<Integer, M_Role> lesRoles) {
        this.lesUtilisateurs = lesUtilisateurs;
        this.lesRoles = lesRoles;
        dm_tb_Utilisateur = (DefaultTableModel) tb_Utilisateurs.getModel();
        dm_tb_Utilisateur.setRowCount(lesUtilisateurs.size());
        ligne = 0;

        for (Integer uneCle : lesUtilisateurs.keySet()) {
            unUtilisateurs = lesUtilisateurs.get(uneCle);
            tb_Utilisateurs.setValueAt(unUtilisateurs.getIdUtilisateur(), ligne, 0);
            tb_Utilisateurs.setValueAt(unUtilisateurs.getNom(), ligne, 1);
            tb_Utilisateurs.setValueAt(unUtilisateurs.getPrenom(), ligne, 2);
            ligne++;
        }

        cb_Role.removeAllItems();

        for (Integer uneCle : lesRoles.keySet()) {
            unRole = lesRoles.get(uneCle);
            cb_Role.addItem(unRole.getLibelle());
        }

        cb_Role.setSelectedItem(-1);

        lesClesRoles = lesRoles.keySet().toArray();

        pn_details.setVisible(false);
        bt_enreg.setVisible(false);
        bt_annuler.setVisible(false);
        ed_motpasse.setVisible(false);
        lb_motpasse.setVisible(false);
        ed_id.setEditable(false);
        ed_login.setEditable(false);
        ed_mail.setEditable(false);
        ed_nom.setEditable(false);
        ed_prenom.setEditable(false);
        ed_telephone.setEditable(false);
        cb_actif.setEnabled(false);
        ed_dateMP.setEditable(false);
        
        SwingLayout.open(this);
        
    }

    /**
     * Creates new form V_Utilisateur_Admin
     */
    public V_Utilisateur_Admin(java.awt.Frame parent, boolean modal, C_FutaieConnect leControleur) {
        super(parent, modal);
        initComponents();
        setTitle("Gestion des utilisateurs");
        SwingLayout.equalButtons(bt_ajouter, bt_Modifier, bt_Supprimer);
        SwingLayout.equalButtons(bt_enreg, bt_annuler);
        var pn_ListeUtilisateurs = new javax.swing.JPanel(new java.awt.BorderLayout(12, 0));
        var tableSize = sp_Utilisateur.getPreferredSize();
        sp_Utilisateur.setPreferredSize(new java.awt.Dimension(tableSize.width, 220));
        pn_ListeUtilisateurs.add(sp_Utilisateur, java.awt.BorderLayout.CENTER);
        pn_ListeUtilisateurs.add(pn_boutons, java.awt.BorderLayout.EAST);
        SwingLayout.stack(this, 740, true, pn_ListeUtilisateurs, pn_details);
        this.leControl = leControleur;
        tb_Utilisateurs.getSelectionModel().addListSelectionListener((ListSelectionEvent event) -> {
            if (!event.getValueIsAdjusting()) {
                updateDetailListe();
            }
        });
    }

    private void updateDetailListe() {
        ligneSelect = tb_Utilisateurs.getSelectedRow();
        
        if (ligneSelect >= 0 && ligneSelect < lesUtilisateurs.size()) {
            uneCle = (Integer) tb_Utilisateurs.getValueAt(ligneSelect, 0);
            unUtilisateurs = lesUtilisateurs.get(uneCle);

            ed_id.setText(String.valueOf(unUtilisateurs.getIdUtilisateur()));
            ed_nom.setText(unUtilisateurs.getNom());
            ed_prenom.setText(unUtilisateurs.getPrenom());
            ed_telephone.setText(unUtilisateurs.getTelephone());
            ed_mail.setText(unUtilisateurs.getMail());
            ed_login.setText(unUtilisateurs.getLogin());
            LocalDateTime dateMP = unUtilisateurs.getDatedermodifmp();
            DateTimeFormatter dateformat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String dateTimeMP = dateMP.format(dateformat);
            ed_dateMP.setText(dateTimeMP);
            cb_actif.setSelected(unUtilisateurs.isActif());
            
            //recupérer l'id role de l'utilisateur 
            int idr = unUtilisateurs.getIdRole();
            //récupérer libelle qui correspond a l'id role
            unRole = lesRoles.get(idr);
            String lib = unRole.getLibelle();
            //selectioner dans la combobox le bon libelle
            cb_Role.setSelectedItem(lib);
            pn_details.setVisible(true);
        }
    }

    private void modeEdit(Boolean active) {
        ed_login.setEditable(active);
        ed_nom.setEditable(active);
        ed_prenom.setEditable(active);
        ed_telephone.setEditable(active);
        ed_mail.setEditable(active);
        ed_dateMP.setEditable(false);
        cb_actif.setEnabled(active);
        bt_enreg.setVisible(active);
        cb_Role.setEnabled(active);
        cb_Role.setForeground(Color.BLACK);
        bt_ajouter.setVisible(true);
    }

    private void vider() {
        ed_id.setVisible(false);
        lb_id.setVisible(false);
        ed_login.setText("");
        ed_nom.setText("");
        ed_prenom.setText("");
        ed_telephone.setText("");
        ed_mail.setText("");
        cb_actif.setSelected(false);
        cb_Role.setSelectedIndex(-1);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sp_Utilisateur = new javax.swing.JScrollPane();
        tb_Utilisateurs = new javax.swing.JTable();
        pn_boutons = new javax.swing.JPanel();
        bt_Modifier = new javax.swing.JButton();
        bt_Supprimer = new javax.swing.JButton();
        bt_ajouter = new javax.swing.JButton();
        pn_details = new javax.swing.JPanel();
        ed_id = new javax.swing.JTextField();
        lb_id = new javax.swing.JLabel();
        ed_nom = new javax.swing.JTextField();
        lb_nom = new javax.swing.JLabel();
        ed_prenom = new javax.swing.JTextField();
        lb_prenom = new javax.swing.JLabel();
        lb_telephone = new javax.swing.JLabel();
        ed_telephone = new javax.swing.JTextField();
        ed_mail = new javax.swing.JTextField();
        lb_mail = new javax.swing.JLabel();
        ed_login = new javax.swing.JTextField();
        lb_login = new javax.swing.JLabel();
        lb_motpasse = new javax.swing.JLabel();
        ed_motpasse = new javax.swing.JTextField();
        ed_dateMP = new javax.swing.JTextField();
        lb_dateMP = new javax.swing.JLabel();
        lb_role = new javax.swing.JLabel();
        cb_actif = new javax.swing.JCheckBox();
        cb_Role = new javax.swing.JComboBox<>();
        bt_enreg = new javax.swing.JButton();
        bt_annuler = new javax.swing.JButton();



        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        tb_Utilisateurs.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "id", "nom", "prenom"
            }
        ));
        sp_Utilisateur.setViewportView(tb_Utilisateurs);
        if (tb_Utilisateurs.getColumnModel().getColumnCount() > 0) {
            tb_Utilisateurs.getColumnModel().getColumn(0).setMaxWidth(30);
        }

        bt_Modifier.setText("Modifier");
        bt_Modifier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_ModifierActionPerformed(evt);
            }
        });

        bt_Supprimer.setText("Supprimer");
        bt_Supprimer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_SupprimerActionPerformed(evt);
            }
        });

        bt_ajouter.setText("Ajouter");
        bt_ajouter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_ajouterActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pn_boutonsLayout = new javax.swing.GroupLayout(pn_boutons);
        pn_boutons.setLayout(pn_boutonsLayout);
        pn_boutonsLayout.setHorizontalGroup(
            pn_boutonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pn_boutonsLayout.createSequentialGroup()
                .addContainerGap(36, Short.MAX_VALUE)
                .addGroup(pn_boutonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(bt_Supprimer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bt_Modifier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bt_ajouter, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29))
        );
        pn_boutonsLayout.setVerticalGroup(
            pn_boutonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_boutonsLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(bt_Modifier)
                .addGap(18, 18, 18)
                .addComponent(bt_Supprimer)
                .addGap(18, 18, 18)
                .addComponent(bt_ajouter)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        lb_id.setText("Id :");

        lb_nom.setText("Nom :");

        lb_prenom.setText("Prénom :");

        lb_telephone.setText("Téléphone :");

        lb_mail.setText("Mail :");

        lb_login.setText("Login :");

        lb_motpasse.setText("Mot de passe :");

        lb_dateMP.setText("Dernière MAJ :");

        lb_role.setText("Rôle :");

        cb_actif.setFont(new java.awt.Font("sansserif", 1, 12)); // NOI18N
        cb_actif.setText("Actif");

        bt_enreg.setText("Enrergistrer");
        bt_enreg.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_enregActionPerformed(evt);
            }
        });

        bt_annuler.setText("Annuler");
        bt_annuler.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_annulerActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pn_detailsLayout = new javax.swing.GroupLayout(pn_details);
        pn_details.setLayout(pn_detailsLayout);
        pn_detailsLayout.setHorizontalGroup(
            pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_detailsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pn_detailsLayout.createSequentialGroup()
                        .addGap(69, 69, 69)
                        .addComponent(bt_enreg)
                        .addGap(31, 31, 31)
                        .addComponent(bt_annuler))
                    .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(pn_detailsLayout.createSequentialGroup()
                            .addGap(16, 16, 16)
                            .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(lb_login)
                                .addComponent(lb_mail)
                                .addComponent(lb_telephone)
                                .addComponent(lb_prenom)
                                .addComponent(lb_nom)
                                .addComponent(lb_id))
                            .addGap(18, 18, 18)
                            .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(cb_actif)
                                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(ed_login)
                                    .addComponent(ed_mail)
                                    .addComponent(ed_nom)
                                    .addComponent(ed_prenom)
                                    .addComponent(ed_telephone, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(ed_id, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGroup(pn_detailsLayout.createSequentialGroup()
                            .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(lb_role)
                                .addComponent(lb_dateMP)
                                .addComponent(lb_motpasse))
                            .addGap(18, 18, 18)
                            .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(cb_Role, 0, 233, Short.MAX_VALUE)
                                .addComponent(ed_dateMP)
                                .addComponent(ed_motpasse)))))
                .addGap(30, 30, 30))
        );
        pn_detailsLayout.setVerticalGroup(
            pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_detailsLayout.createSequentialGroup()
                .addGap(59, 59, 59)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_id)
                    .addComponent(ed_id, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_nom)
                    .addComponent(ed_nom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_prenom)
                    .addComponent(ed_prenom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_telephone)
                    .addComponent(ed_telephone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_mail)
                    .addComponent(ed_mail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addComponent(cb_actif)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_login)
                    .addComponent(ed_login, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_motpasse)
                    .addComponent(ed_motpasse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_dateMP)
                    .addComponent(ed_dateMP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_role)
                    .addComponent(cb_Role, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pn_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(bt_enreg)
                    .addComponent(bt_annuler))
                .addGap(83, 83, 83))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pn_details, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(sp_Utilisateur, javax.swing.GroupLayout.PREFERRED_SIZE, 347, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(28, 28, 28)
                        .addComponent(pn_boutons, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(43, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addComponent(sp_Utilisateur, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(68, 68, 68)
                        .addComponent(pn_boutons, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(35, 35, 35)
                .addComponent(pn_details, javax.swing.GroupLayout.PREFERRED_SIZE, 431, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void bt_ModifierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_ModifierActionPerformed
        if (tb_Utilisateurs.getSelectedRow() != -1) {
            this.modeEdit(true);

            ed_motpasse.setVisible(false);
            lb_motpasse.setVisible(false);
            bt_ajouter.setVisible(false);
            bt_annuler.setVisible(true);
            tb_Utilisateurs.setEnabled(false);
            pn_boutons.setVisible(false);

            modif = true;
        }
    }//GEN-LAST:event_bt_ModifierActionPerformed

    private void bt_SupprimerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_SupprimerActionPerformed
        int dialogResult = JOptionPane.showConfirmDialog(this, "Etes-vous sûre de vouloir supprimer l'utilisateur " + ed_prenom.getText() + " " + ed_nom.getText() + " ?", "Warning", JOptionPane.YES_NO_OPTION);
        if (dialogResult == JOptionPane.YES_OPTION) {

            try {
                leControl.sup_utilisateur(uneCle);
            } catch (SQLException ex) {
                Logger.getLogger(V_Utilisateur_Admin.class.getName()).log(Level.SEVERE, null, ex);
            }

        }
    }//GEN-LAST:event_bt_SupprimerActionPerformed

    private void bt_enregActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_enregActionPerformed
        String nom, prenom, telephone, mail, login, mp;
        int idRole;
        boolean actif;

        this.modeEdit(false);
        tb_Utilisateurs.setEnabled(true);
        pn_boutons.setVisible(true);

        nom = ed_nom.getText();
        prenom = ed_prenom.getText();
        telephone = ed_telephone.getText();
        mail = ed_mail.getText();
        login = ed_login.getText();
        actif = cb_actif.isSelected();
        mp = ed_motpasse.getText();

        int roleSelectionne = cb_Role.getSelectedIndex();
        idRole = (int) lesClesRoles[roleSelectionne];

        if (!modif) {
            try {
                leControl.ajout_utilisateur(uneCle, nom, prenom, login, mp, null, telephone, mail, actif, idRole);
            } catch (SQLException ex) {
                Logger.getLogger(V_Utilisateur_Admin.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            try {
                leControl.modif_utilisateur(uneCle, nom, prenom, login, null, telephone, mail, actif, idRole);
            } catch (SQLException ex) {
                Logger.getLogger(V_Utilisateur_Admin.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        System.out.println(idRole);

        ed_id.setVisible(true);
        lb_id.setVisible(true);
        tb_Utilisateurs.setVisible(true);
    }//GEN-LAST:event_bt_enregActionPerformed

    private void bt_annulerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_annulerActionPerformed
        this.modeEdit(false);
        tb_Utilisateurs.setEnabled(true);
        pn_boutons.setVisible(true);
        tb_Utilisateurs.setVisible(true);
        lb_motpasse.setVisible(false);
        ed_motpasse.setVisible(false);

        bt_ajouter.setVisible(true);
        bt_annuler.setVisible(false);
        this.updateDetailListe();
    }//GEN-LAST:event_bt_annulerActionPerformed

    private void bt_ajouterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_ajouterActionPerformed
        this.modeEdit(true);
        tb_Utilisateurs.setVisible(false);
        pn_boutons.setVisible(false);
        pn_details.setVisible(true);
        lb_motpasse.setVisible(true);
        ed_motpasse.setVisible(true);
        ed_motpasse.setEditable(true);
        bt_ajouter.setVisible(false);
        bt_annuler.setVisible(true);

        this.vider();
        modif = false;
    }//GEN-LAST:event_bt_ajouterActionPerformed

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
            java.util.logging.Logger.getLogger(V_Utilisateur_Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(V_Utilisateur_Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(V_Utilisateur_Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(V_Utilisateur_Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                V_Utilisateur_Admin dialog = new V_Utilisateur_Admin(new javax.swing.JFrame(), true, null);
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
    private javax.swing.JButton bt_Modifier;
    private javax.swing.JButton bt_Supprimer;
    private javax.swing.JButton bt_ajouter;
    private javax.swing.JButton bt_annuler;
    private javax.swing.JButton bt_enreg;
    private javax.swing.JCheckBox cb_actif;
    private javax.swing.JComboBox<String> cb_Role;
    private javax.swing.JTextField ed_dateMP;
    private javax.swing.JTextField ed_id;
    private javax.swing.JTextField ed_login;
    private javax.swing.JTextField ed_mail;
    private javax.swing.JTextField ed_motpasse;
    private javax.swing.JTextField ed_nom;
    private javax.swing.JTextField ed_prenom;
    private javax.swing.JTextField ed_telephone;
    private javax.swing.JLabel lb_dateMP;
    private javax.swing.JLabel lb_id;
    private javax.swing.JLabel lb_login;
    private javax.swing.JLabel lb_mail;
    private javax.swing.JLabel lb_motpasse;
    private javax.swing.JLabel lb_nom;
    private javax.swing.JLabel lb_prenom;
    private javax.swing.JLabel lb_role;
    private javax.swing.JLabel lb_telephone;
    private javax.swing.JPanel pn_boutons;
    private javax.swing.JPanel pn_details;
    private javax.swing.JScrollPane sp_Utilisateur;
    private javax.swing.JTable tb_Utilisateurs;
    // End of variables declaration//GEN-END:variables
}
