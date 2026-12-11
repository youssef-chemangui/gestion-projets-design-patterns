
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestionProjet implements Sujet {
	private final ProjetVerification verificateur = new ProjetVerification();
	private ArrayList<Projet> Projets = new ArrayList<>();
	private List<ProjetVerification.ErreurProjet> erreurs = new ArrayList<>();
	private List<Observateur> observateurs = new ArrayList<>();

	public ArrayList<Projet> getProjets() {
		return Projets;
	}

	public void setProjets(ArrayList<Projet> Projets) {
		this.Projets = Projets;
	}

	public List<ProjetVerification.ErreurProjet> getErreurs() {
		return erreurs;
	}

	public void ajouter(String nom, LocalDate DateDebut, LocalDate DateFin,
			String nomEquipe, int nombre, String[] intitules, int[] durees, boolean[] estTermines) {
		Projet p = ProjetUsine.creeProjetStandard(nom, DateDebut, DateFin, nomEquipe, nombre,
				intitules, durees, estTermines);
		erreurs = verificateur.verifier(p, Projets);
		if (erreurs.isEmpty()) {
			Projets.add(p);
			notifierObservateurs();
		}
	}

	public Projet consulter(String nom) {
		for (Projet p : Projets) {
			if (p.getNom().equals(nom)) {
				return p;
			}
		}
		return null;
	}

	// vérifie un projet de la liste (Projet_null si le nom n'existe pas)
	public List<ProjetVerification.ErreurProjet> verifier(String nomProjet) {
		erreurs = verificateur.verifier(consulter(nomProjet), Projets);
		return erreurs;
	}

	public void modifier(String nom, String NouveauNom, LocalDate NouveauDateDebut, LocalDate NouveauDateFin) {
		Projet p = consulter(nom);
		erreurs = verificateur.verifier(p, Projets);   // Projet_null si le projet n'existe pas
		if (erreurs.isEmpty()) {
			String ancienNom = p.getNom();
			LocalDate ancienneDateDebut = p.getDateDebut();
			LocalDate ancienneDateFin = p.getDateFin();

			p.setNom(NouveauNom);
			p.setDateDebut(NouveauDateDebut);
			p.setDateFin(NouveauDateFin);

			erreurs = verificateur.verifier(p, Projets);
			if (!erreurs.isEmpty()) {
				p.setNom(ancienNom);
				p.setDateDebut(ancienneDateDebut);
				p.setDateFin(ancienneDateFin);
			} else {
				notifierObservateurs();
			}
		}
	}

	public void ajouterTache(String nomProjet, String intitule, int duree, String nomEquipe, boolean terminee) {
		Projet p = consulter(nomProjet);
		erreurs = verificateur.verifier(p, Projets);   // Projet_null si le projet n'existe pas
		if (erreurs.isEmpty()) {
			Tache t = new Tache(intitule, duree, terminee, p.ConsulterEquipe(nomEquipe));
			p.ajouterTache(t);

			erreurs = verificateur.verifier(p, Projets);
			if (!erreurs.isEmpty()) {
				p.getTaches().remove(t);   // on annule l'ajout
			} else {
				notifierObservateurs();
			}
		}
	}

	public void supprimerTache(String nomProjet, String intitule) {
		Projet p = consulter(nomProjet);
		erreurs = verificateur.verifier(p, Projets);
		if (erreurs.isEmpty()) {
			p.supprimerTache(intitule);
			notifierObservateurs();
		}
	}

	public void supprimer(String nom) {
		Projets.remove(consulter(nom));
		notifierObservateurs();
	}

	public void importerProjets(String chemin) {
		List<Projet> importes = ImporterUsine.creerProjets(chemin);

		erreurs = verificateur.verifier(importes, Projets);
		if (erreurs.isEmpty()) {
			Projets.addAll(importes);
			notifierObservateurs();
		}
	}

	// Affichages avec les visiteurs : ils renvoient le texte à afficher
	public String afficherHierarchique() {
		VisiteurHierarchique v = new VisiteurHierarchique();
		for (Projet p : Projets) {
			p.applique(v);
		}
		return v.getTexte();
	}

	public String afficherPlat() {
		VisiteurPlat v = new VisiteurPlat();
		for (Projet p : Projets) {
			p.applique(v);
		}
		return v.getTexte();
	}

	@Override
	public void ajouterObservateur(Observateur o) {
		observateurs.add(o);
	}

	@Override
	public void supprimerObservateur(Observateur o) {
		observateurs.remove(o);
	}

	@Override
	public void notifierObservateurs() {
		// on parcourt une copie : une vue peut se retirer pendant la notification
		for (Observateur o : new ArrayList<>(observateurs)) {
			o.actualiser();
		}
	}
}
