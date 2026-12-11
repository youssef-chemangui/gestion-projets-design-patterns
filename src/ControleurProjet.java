import java.time.LocalDate;
import java.util.List;

public class ControleurProjet {

    private GestionProjet projet;

    public ControleurProjet(GestionProjet projet) {
        this.projet = projet;
    }

    public void ajouterProjet(String nom, LocalDate DateDebut, LocalDate DateFin,
			String nomEquipe, int nombre, String[] intitules, int[] durees, boolean[] estTermines) {
        projet.ajouter(nom, DateDebut, DateFin, nomEquipe, nombre, intitules, durees, estTermines);
    }

    public Projet consulter(String nom) {
        return projet.consulter(nom);
    }

    public void modifierProjet(String nom, String nouveauNom,
                              LocalDate nouvelleDateD,
                              LocalDate nouvelleDateF) {

        projet.modifier(nom, nouveauNom, nouvelleDateD, nouvelleDateF);
    }

    public void supprimerProjet(String nom) {
        projet.supprimer(nom);
    }

    public List<ProjetVerification.ErreurProjet> verifierProjet(String nom) {
        return projet.verifier(nom);
    }

    public void importerProjets(String chemin) {
        projet.importerProjets(chemin);
    }

    public List<Projet> getProjets() {
        return projet.getProjets();
    }

    public List<ProjetVerification.ErreurProjet> getErreurs() {
        return projet.getErreurs();
    }

    public void ajouterTache(String nomProjet, String intitule, int duree, String nomEquipe, boolean terminee) {
    	projet.ajouterTache(nomProjet, intitule, duree, nomEquipe, terminee);
    }

    public void supprimerTache(String nomProjet, String intitule) {
    	projet.supprimerTache(nomProjet, intitule);
    }

    // texte des deux affichages (visiteurs), pour les vues
    public String texteHierarchique() {
        return projet.afficherHierarchique();
    }

    public String textePlat() {
        return projet.afficherPlat();
    }
}
