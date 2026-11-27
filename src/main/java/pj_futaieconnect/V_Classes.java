package pj_futaieconnect;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Affiche les effectifs des classes et permet de modifier leurs paramètres. */
public class V_Classes extends JDialog {
    private final C_FutaieConnect leControl;
    private List<M_Classe> lesClasses = List.of();
    private final DefaultTableModel dm_tb_Classes = new DefaultTableModel(
            new String[]{"Code", "Classe", "Année", "Effectif", "Limite"}, 0) {
        @Override public boolean isCellEditable(int ligne, int colonne) { return false; }
        @Override public Class<?> getColumnClass(int colonne) { return colonne >= 3 ? Integer.class : String.class; }
    };
    private final JTable tb_Classes = new JTable(dm_tb_Classes);
    private final JButton bt_Modifier = new JButton("Modifier la classe");
    private final JButton bt_AjouterEtudiant = new JButton("Ajouter un étudiant");

    public V_Classes(Frame parent, boolean modal, C_FutaieConnect leControleur) {
        super(parent, "Gestion des classes", modal);
        leControl = leControleur;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        tb_Classes.setAutoCreateRowSorter(true);
        tb_Classes.getColumnModel().getColumn(1).setPreferredWidth(255);
        tb_Classes.setPreferredScrollableViewportSize(new java.awt.Dimension(650, 270));
        tb_Classes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        var pn_Boutons = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        pn_Boutons.add(bt_Modifier);
        pn_Boutons.add(bt_AjouterEtudiant);
        SwingLayout.equalButtons(bt_Modifier, bt_AjouterEtudiant);
        bt_Modifier.addActionListener(event -> modifierClasse());
        bt_AjouterEtudiant.addActionListener(event -> ajouterEtudiant());
        tb_Classes.getSelectionModel().addListSelectionListener(event -> actualiserBoutons());

        var pn_Classes = new JPanel(new BorderLayout(0, 8));
        pn_Classes.add(new JLabel("Une limite vide signifie que la classe est sans limite."), BorderLayout.NORTH);
        pn_Classes.add(new JScrollPane(tb_Classes), BorderLayout.CENTER);
        pn_Classes.add(pn_Boutons, BorderLayout.SOUTH);
        pack();
        SwingLayout.stack(this, 740, false, pn_Classes);
        actualiserBoutons();
    }

    public void afficher(List<M_Classe> classes) {
        chargerClasses(classes);
        SwingLayout.open(this);
    }

    private void chargerClasses(List<M_Classe> classes) {
        lesClasses = classes;
        dm_tb_Classes.setRowCount(0);
        for (M_Classe classe : classes) {
            dm_tb_Classes.addRow(new Object[]{classe.getCodeClasse(), classe.getLibelle(),
                    classe.getCodeAs(), classe.getEffectif(), classe.getCapaciteMax()});
        }
        actualiserBoutons();
    }

    private M_Classe classeSelectionnee() {
        int ligne = tb_Classes.getSelectedRow();
        if (ligne < 0) return null;
        int index = tb_Classes.convertRowIndexToModel(ligne);
        return index < lesClasses.size() ? lesClasses.get(index) : null;
    }

    private void actualiserBoutons() {
        M_Classe classe = classeSelectionnee();
        bt_Modifier.setEnabled(classe != null);
        bt_AjouterEtudiant.setEnabled(classe != null);
    }

    private void modifierClasse() {
        M_Classe classe = classeSelectionnee();
        if (classe == null) return;
        var ed_Libelle = new JTextField(classe.getLibelle(), 24);
        var ed_CapaciteMax = new JTextField(classe.getCapaciteMax() == null ? "" : classe.getCapaciteMax().toString(), 8);
        var pn_Modification = new JPanel(new GridLayout(2, 2, 8, 8));
        pn_Modification.add(new JLabel("Nom de la classe :"));
        pn_Modification.add(ed_Libelle);
        pn_Modification.add(new JLabel("Effectif maximal :"));
        pn_Modification.add(ed_CapaciteMax);
        while (JOptionPane.showConfirmDialog(this, pn_Modification, "Modifier " + classe.getCodeClasse(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                String saisie = ed_CapaciteMax.getText().strip();
                Integer limite = saisie.isEmpty() ? null : Integer.valueOf(saisie);
                leControl.modif_Classe(classe.getCodeClasse(), classe.getCodeAs(), ed_Libelle.getText(), limite);
                chargerClasses(leControl.listeClasses());
                return;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Saisis un nombre entier ou laisse le champ vide.");
            } catch (M_Classe.ClasseInvalide ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                signalerErreur(ex);
                return;
            }
        }
    }

    /** Ouvre le formulaire étudiant avec la classe déjà sélectionnée. */
    private void ajouterEtudiant() {
        M_Classe classe = classeSelectionnee();
        if (classe == null) return;
        if (classe.getCapaciteMax() != null && classe.getEffectif() >= classe.getCapaciteMax()) {
            JOptionPane.showMessageDialog(this, "Cette classe a atteint son effectif maximal.");
            return;
        }
        try {
            leControl.aff_V_Etudiants(classe.getCodeClasse(), classe.getCodeAs());
            chargerClasses(leControl.listeClasses());
        } catch (SQLException ex) {
            signalerErreur(ex);
        }
    }

    private void signalerErreur(SQLException ex) {
        Logger.getLogger(V_Classes.class.getName()).log(Level.WARNING, "Gestion des classes", ex);
        JOptionPane.showMessageDialog(this, "Impossible de terminer cette opération.", "Gestion des classes", JOptionPane.ERROR_MESSAGE);
    }
}
