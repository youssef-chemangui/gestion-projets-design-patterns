import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

// Vue graphique : liste des projets (onglet 1) + affichages des deux visiteurs (onglets 2 et 3)
public class VueListeProjets extends JFrame implements Observateur {

	private GestionProjet projets;
	private ControleurProjet controleur;

	private DefaultTableModel modeleTable;
	private JTable table;
	private JTextArea zoneHierarchique = new JTextArea();
	private JTextArea zonePlat = new JTextArea();
	private JLabel statut = new JLabel(" ");

	private JTextField champNom = new JTextField("", 10);
	private JTextField champDebut = new JTextField("2026-01-01", 8);
	private JTextField champFin = new JTextField("2026-12-31", 8);
	private JTextField champEquipe = new JTextField("", 8);
	private JTextField champNombre = new JTextField("1", 3);

	public VueListeProjets(GestionProjet projets, ControleurProjet controleur) {
		this.projets = projets;
		this.controleur = controleur;
		projets.ajouterObservateur(this);

		setTitle("Liste des projets");
		setSize(900, 520);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());

		// ----- onglet 1 : la table des projets -----
		modeleTable = new DefaultTableModel(
				new String[] { "Nom", "Date début", "Date fin", "Equipes", "Tâches" }, 0) {
			@Override
			public boolean isCellEditable(int ligne, int colonne) {
				return false;
			}
		};
		table = new JTable(modeleTable);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		JPanel formulaire = new JPanel(new FlowLayout(FlowLayout.LEFT));
		formulaire.add(new JLabel("Nom"));
		formulaire.add(champNom);
		formulaire.add(new JLabel("Début"));
		formulaire.add(champDebut);
		formulaire.add(new JLabel("Fin"));
		formulaire.add(champFin);
		formulaire.add(new JLabel("Equipe"));
		formulaire.add(champEquipe);
		formulaire.add(new JLabel("Nb"));
		formulaire.add(champNombre);

		JButton boutonAjouter = new JButton("Ajouter");
		JButton boutonSupprimer = new JButton("Supprimer");
		JButton boutonVerifier = new JButton("Vérifier");
		JButton boutonOuvrir = new JButton("Ouvrir");
		JButton boutonImporter = new JButton("Importer XML");

		boutonAjouter.addActionListener(e -> actionAjouter());
		boutonSupprimer.addActionListener(e -> actionSupprimer());
		boutonVerifier.addActionListener(e -> actionVerifier());
		boutonOuvrir.addActionListener(e -> actionOuvrir());
		boutonImporter.addActionListener(e -> actionImporter());

		JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
		boutons.add(boutonAjouter);
		boutons.add(boutonSupprimer);
		boutons.add(boutonVerifier);
		boutons.add(boutonOuvrir);
		boutons.add(boutonImporter);

		JPanel haut = new JPanel(new BorderLayout());
		haut.add(formulaire, BorderLayout.NORTH);
		haut.add(boutons, BorderLayout.SOUTH);

		JPanel ongletProjets = new JPanel(new BorderLayout());
		ongletProjets.add(haut, BorderLayout.NORTH);
		ongletProjets.add(new JScrollPane(table), BorderLayout.CENTER);

		// ----- onglets 2 et 3 : affichages des visiteurs -----
		zoneHierarchique.setEditable(false);
		zoneHierarchique.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		zonePlat.setEditable(false);
		zonePlat.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

		JTabbedPane onglets = new JTabbedPane();
		onglets.addTab("Projets", ongletProjets);
		onglets.addTab("Affichage hiérarchique", new JScrollPane(zoneHierarchique));
		onglets.addTab("Affichage à plat", new JScrollPane(zonePlat));

		add(onglets, BorderLayout.CENTER);
		add(statut, BorderLayout.SOUTH);

		actualiser();
		setVisible(true);
	}

	// ----- actions (appelées par les boutons ou par les tests) -----
	public void ajouterProjet(String nom, LocalDate DateDebut, LocalDate DateFin,
			String nomEquipe, int nombre, String[] intitules, int[] durees, boolean[] estTermines) {
		controleur.ajouterProjet(nom, DateDebut, DateFin, nomEquipe, nombre,
				intitules, durees, estTermines);
		afficherResultat("Projet " + nom + " ajouté");
	}

	public void supprimerProjet(String nom) {
		controleur.supprimerProjet(nom);
		afficherSucces("Projet " + nom + " supprimé");
	}

	public void verifierProjet(String nom) {
		List<ProjetVerification.ErreurProjet> erreurs = controleur.verifierProjet(nom);
		if (erreurs.isEmpty()) {
			afficherSucces("Projet " + nom + " valide");
		} else {
			afficherErreurs(erreurs);
		}
	}

	// ----- boutons -----
	private String nomSelectionne() {
		int ligne = table.getSelectedRow();
		if (ligne == -1) {
			return null;
		}
		return (String) modeleTable.getValueAt(ligne, 0);
	}

	private void actionAjouter() {
		try {
			LocalDate debut = LocalDate.parse(champDebut.getText().trim());
			LocalDate fin = LocalDate.parse(champFin.getText().trim());
			int nombre = Integer.parseInt(champNombre.getText().trim());

			ajouterProjet(champNom.getText().trim(), debut, fin, champEquipe.getText().trim(), nombre,
					new String[] { "spec", "dev", "tests" },
					new int[] { 7, 7, 7 },
					new boolean[] { false, false, false });
		} catch (DateTimeParseException ex) {
			afficherMessageErreur("Date invalide (format AAAA-MM-JJ)");
		} catch (NumberFormatException ex) {
			afficherMessageErreur("Le nombre de personnes doit être un entier");
		}
	}

	private void actionSupprimer() {
		String nom = nomSelectionne();
		if (nom == null) {
			afficherMessageErreur("Sélectionne un projet dans la table");
		} else {
			supprimerProjet(nom);
		}
	}

	private void actionVerifier() {
		String nom = nomSelectionne();
		if (nom == null) {
			afficherMessageErreur("Sélectionne un projet dans la table");
		} else {
			verifierProjet(nom);
		}
	}

	private void actionOuvrir() {
		String nom = nomSelectionne();
		if (nom == null) {
			afficherMessageErreur("Sélectionne un projet dans la table");
		} else {
			new VueProjet(projets, nom, controleur);
		}
	}

	private void actionImporter() {
		JFileChooser choix = new JFileChooser(new File("src"));
		if (choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			int avant = controleur.getProjets().size();
			controleur.importerProjets(choix.getSelectedFile().getPath());
			int importes = controleur.getProjets().size() - avant;
			afficherResultat(importes + " projet(s) importé(s)");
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

	// affiche le succès, ou les erreurs de la dernière action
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
		modeleTable.setRowCount(0);
		for (Projet p : projets.getProjets()) {
			modeleTable.addRow(new Object[] { p.getNom(), p.getDateDebut(), p.getDateFin(),
					p.getEquipes().size(), p.getTaches().size() });
		}
		zoneHierarchique.setText(controleur.texteHierarchique());
		zonePlat.setText(controleur.textePlat());
	}
}
