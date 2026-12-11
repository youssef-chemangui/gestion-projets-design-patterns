import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

// Vue graphique : détail d'un projet (modification, ajout et suppression de tâches)
public class VueProjet extends JFrame implements Observateur {

	private GestionProjet projets;
	private String nomProjet;
	private ControleurProjet controleur;

	private JTextField champNom = new JTextField(12);
	private JTextField champDebut = new JTextField(8);
	private JTextField champFin = new JTextField(8);
	private JLabel labelEquipes = new JLabel(" ");

	private DefaultTableModel modeleTaches;
	private JTable tableTaches;

	private JTextField champIntitule = new JTextField(10);
	private JTextField champDuree = new JTextField("1", 3);
	private JComboBox<String> comboEquipe = new JComboBox<>();
	private JCheckBox caseTerminee = new JCheckBox("Terminée");
	private JLabel statut = new JLabel(" ");

	public VueProjet(GestionProjet projets, String nomProjet, ControleurProjet controleur) {
		this.projets = projets;
		this.nomProjet = nomProjet;
		this.controleur = controleur;
		projets.ajouterObservateur(this);

		setSize(750, 450);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout());

		// quand la fenêtre se ferme, elle n'observe plus le modèle
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				VueProjet.this.projets.supprimerObservateur(VueProjet.this);
			}
		});

		// ----- haut : nom, dates, équipes -----
		JButton boutonModifier = new JButton("Modifier");
		boutonModifier.addActionListener(e -> actionModifier());

		JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
		ligne1.add(new JLabel("Nom"));
		ligne1.add(champNom);
		ligne1.add(new JLabel("Début"));
		ligne1.add(champDebut);
		ligne1.add(new JLabel("Fin"));
		ligne1.add(champFin);
		ligne1.add(boutonModifier);

		JPanel haut = new JPanel(new GridLayout(2, 1));
		haut.add(ligne1);
		haut.add(labelEquipes);
		add(haut, BorderLayout.NORTH);

		// ----- centre : les tâches -----
		modeleTaches = new DefaultTableModel(
				new String[] { "Intitulé", "Durée (jours)", "Equipe", "Etat" }, 0) {
			@Override
			public boolean isCellEditable(int ligne, int colonne) {
				return false;
			}
		};
		tableTaches = new JTable(modeleTaches);
		tableTaches.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		add(new JScrollPane(tableTaches), BorderLayout.CENTER);

		// ----- bas : ajout et suppression de tâche -----
		JButton boutonAjouterTache = new JButton("Ajouter la tâche");
		JButton boutonSupprimerTache = new JButton("Supprimer la tâche");
		boutonAjouterTache.addActionListener(e -> actionAjouterTache());
		boutonSupprimerTache.addActionListener(e -> actionSupprimerTache());

		JPanel ligneTache = new JPanel(new FlowLayout(FlowLayout.LEFT));
		ligneTache.add(new JLabel("Intitulé"));
		ligneTache.add(champIntitule);
		ligneTache.add(new JLabel("Durée"));
		ligneTache.add(champDuree);
		ligneTache.add(comboEquipe);
		ligneTache.add(caseTerminee);
		ligneTache.add(boutonAjouterTache);
		ligneTache.add(boutonSupprimerTache);

		JPanel bas = new JPanel(new GridLayout(2, 1));
		bas.add(ligneTache);
		bas.add(statut);
		add(bas, BorderLayout.SOUTH);

		actualiser();
		setVisible(true);
	}

	// ----- actions (appelées par les boutons ou par les tests) -----
	public void modifierProjet(String nouveauNom, LocalDate debut, LocalDate fin) {
		String ancienNom = nomProjet;
		nomProjet = nouveauNom;   // la notification arrive pendant la modification
		controleur.modifierProjet(ancienNom, nouveauNom, debut, fin);

		List<ProjetVerification.ErreurProjet> erreurs = controleur.getErreurs();
		if (erreurs.isEmpty()) {
			afficherSucces("Projet modifié");
		} else {
			nomProjet = ancienNom;   // modification refusée : on garde l'ancien nom
			afficherErreurs(erreurs);
		}
	}

	public void ajouterTache(String intitule, int duree, String nomEquipe, boolean terminee) {
		controleur.ajouterTache(nomProjet, intitule, duree, nomEquipe, terminee);
		afficherResultat("Tâche " + intitule + " ajoutée");
	}

	public void supprimerTache(String intitule) {
		controleur.supprimerTache(nomProjet, intitule);
		afficherResultat("Tâche " + intitule + " supprimée");
	}

	// ----- boutons -----
	private void actionModifier() {
		try {
			LocalDate debut = LocalDate.parse(champDebut.getText().trim());
			LocalDate fin = LocalDate.parse(champFin.getText().trim());
			modifierProjet(champNom.getText().trim(), debut, fin);
		} catch (DateTimeParseException ex) {
			afficherMessageErreur("Date invalide (format AAAA-MM-JJ)");
		}
	}

	private void actionAjouterTache() {
		try {
			int duree = Integer.parseInt(champDuree.getText().trim());
			String nomEquipe = (String) comboEquipe.getSelectedItem();
			ajouterTache(champIntitule.getText().trim(), duree, nomEquipe, caseTerminee.isSelected());
		} catch (NumberFormatException ex) {
			afficherMessageErreur("La durée doit être un entier");
		}
	}

	private void actionSupprimerTache() {
		int ligne = tableTaches.getSelectedRow();
		if (ligne == -1) {
			afficherMessageErreur("Sélectionne une tâche dans la table");
		} else {
			supprimerTache((String) modeleTaches.getValueAt(ligne, 0));
		}
	}

	// ----- messages -----
	private void afficherSucces(String message) {
		statut.setForeground(new Color(0, 120, 0));
		statut.setText(message);
	}

	private void afficherMessageErreur(String message) {
		statut.setForeground(Color.RED);
		statut.setText(message);
	}

	private void afficherErreurs(List<ProjetVerification.ErreurProjet> erreurs) {
		String texte = "";
		for (ProjetVerification.ErreurProjet e : erreurs) {
			texte = texte + e.getEmplacement() + " ; ";
		}
		afficherMessageErreur("Erreur : " + texte);
	}

	private void afficherResultat(String messageSucces) {
		List<ProjetVerification.ErreurProjet> erreurs = controleur.getErreurs();
		if (erreurs.isEmpty()) {
			afficherSucces(messageSucces);
		} else {
			afficherErreurs(erreurs);
		}
	}

	// ----- appelée par le modèle (Observer) -----
	@Override
	public void actualiser() {
		Projet p = projets.consulter(nomProjet);

		// le projet a été supprimé : la fenêtre se ferme
		if (p == null) {
			dispose();
			return;
		}

		setTitle("Projet : " + p.getNom());
		champNom.setText(p.getNom());
		champDebut.setText(p.getDateDebut().toString());
		champFin.setText(p.getDateFin().toString());

		String equipes = "Equipes : ";
		for (Equipe e : p.getEquipes()) {
			equipes = equipes + e.getnomEquipe() + " (" + e.getNombreEquipe() + " personnes)   ";
		}
		labelEquipes.setText(equipes);

		Object selection = comboEquipe.getSelectedItem();
		comboEquipe.removeAllItems();
		for (Equipe e : p.getEquipes()) {
			comboEquipe.addItem(e.getnomEquipe());
		}
		if (selection != null) {
			comboEquipe.setSelectedItem(selection);
		}

		modeleTaches.setRowCount(0);
		for (Tache t : p.getTaches()) {
			String equipe = "aucune";
			if (t.getEquipeAffectee() != null) {
				equipe = t.getEquipeAffectee().getnomEquipe();
			}
			String etat = "En cours";
			if (t.isEstTermine()) {
				etat = "Terminée";
			}
			modeleTaches.addRow(new Object[] { t.getIntitule(), t.getDuree(), equipe, etat });
		}
	}
}
