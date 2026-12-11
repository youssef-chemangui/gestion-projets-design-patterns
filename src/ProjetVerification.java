import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProjetVerification {
	
	public enum TypeErreur{
		Projet_null,
		Nom_Projet_vide,
		Date_null,
		Date_fin_non_valide,
		Equipes_null,
		Nom_Equipe_vide,
		Tache_null,
		Nom_Tache_null,
		Duree_non_positive, 
		equipe_null, 
		Equipe_tache_absente,
		Nom_Equipe_double,
		Projet_existe;
		
	}
    public static class ErreurProjet {
        private final TypeErreur code;
        private final String detail;
        private final String emplacement;

        public ErreurProjet(TypeErreur code, String detail,String emplacement) {
            this.code = code;
            this.detail = detail;
			this.emplacement = emplacement;
        }

        public TypeErreur getCode() {
            return code;
        }
        public String getEmplacement() {
            return emplacement;
        }

        public String getDetail() {
            return detail;
        }

        @Override
        public String toString() {
            String result = code.name();
            result += " : " + detail;
            return result;
        }
        
    }
    
    List<ErreurProjet> verifier(Projet p, List<Projet> existants) {
        List<ErreurProjet> erreurs = new ArrayList<>();
        if (p == null) {
            erreurs.add(new ErreurProjet(TypeErreur.Projet_null,"projet","Le projet est absent"));
            return erreurs;
        }
        String nomProjet = p.getNom();
        if (nomProjet == null || nomProjet.isBlank()) {
            erreurs.add(new ErreurProjet(
                    TypeErreur.Nom_Projet_vide,
                    "projet.nom",
                    "Le nom du projet est vide"
            ));
        }

        if (p.getDateDebut() == null || p.getDateFin() == null) {
            erreurs.add(new ErreurProjet(
                    TypeErreur.Date_null,
                    "projet.dates",
                    "Les dates de début et de fin sont obligatoires"
            ));
        } else if (p.getDateFin().compareTo(p.getDateDebut()) < 0) {
            erreurs.add(new ErreurProjet(
                    TypeErreur.Date_fin_non_valide,
                    "projet.dates",
                    "La date de fin est antérieure à la date de début"
            ));
        }

        List<Equipe> equipes = p.getEquipes();
        Map<String, Integer> nomsEquipes = new HashMap<>();

        if (equipes == null) {
            erreurs.add(new ErreurProjet(
                    TypeErreur.Equipes_null,
                    "projet.equipes",
                    "La liste des équipes est absente"
            ));
        } else {
            for (int i = 0; i < equipes.size(); i++) {
                Equipe equipe = equipes.get(i);
                String chemin = "projet.equipes[" + i + "]";

                if (equipe == null) {
                    erreurs.add(new ErreurProjet(
                            TypeErreur.equipe_null,
                            chemin,
                            "Une équipe de la liste est absente"
                    ));
                    continue;
                }

                String nomEquipe = equipe.getnomEquipe();
                if (nomEquipe == null || nomEquipe.isBlank()) {
                    erreurs.add(new ErreurProjet(
                            TypeErreur.Nom_Equipe_vide,
                            chemin + ".nom",
                            "Le nom de l'équipe est vide"
                    ));
                } else {
                	if (nomsEquipes.containsKey(nomEquipe)) {
                        erreurs.add(new ErreurProjet(
                                TypeErreur.Nom_Equipe_double,
                                chemin + ".nom",
                                "Deux équipes ont le même nom"
                        ));
                    }
                    nomsEquipes.put(nomEquipe, i);
                }
             
                    
            }
        }

        List<Tache> taches = p.getTaches();

        if (taches == null) {
            erreurs.add(new ErreurProjet(
                    TypeErreur.Tache_null,
                    "projet.taches",
                    "La liste des tâches est absente"
            ));
        } else {
            for (int i = 0; i < taches.size(); i++) {
                Tache tache = taches.get(i);
                String chemin = "projet.taches[" + i + "]";

                if (tache == null) {
                    erreurs.add(new ErreurProjet(
                            TypeErreur.Tache_null,
                            chemin,
                            "Une tâche de la liste est absente"
                    ));
                    continue;
                    
                }

                if (tache.getDuree() <= 0) {
                    erreurs.add(new ErreurProjet(
                            TypeErreur.Duree_non_positive,
                            chemin + ".duree",
                            "Durée non strictement positive pour la tâche « "
                                    + tache.getIntitule() + " »"
                    ));
                }

                Equipe equipeAffectee = tache.getEquipeAffectee();
                if (equipes == null || equipeAffectee == null || !equipes.contains(equipeAffectee)) {
                    erreurs.add(new ErreurProjet(TypeErreur.Equipe_tache_absente,chemin + ".equipe","La tâche « " + tache.getIntitule()
                                    + " » n'est pas affectée à une équipe du projet"
                    ));
                }
        
            }
            for (Projet e : existants) {
                if (e != p && e.getNom().equals(nomProjet)) {
                    erreurs.add(new ErreurProjet(TypeErreur.Projet_existe,"projet.nom","Le projet existe déjà"));
                }
            }
        }
		return erreurs;
    }
    
    List<ErreurProjet> verifier(List<Projet> Projetsimporte, List<Projet> existants) {
    	List<ErreurProjet> erreurs = new ArrayList<>();
        List<Projet> deja = new ArrayList<>(existants);

        for (Projet p : Projetsimporte) {
            for (ErreurProjet e : verifier(p, deja)) {
                erreurs.add(e);
            }
            deja.add(p);
        }
        return erreurs;

    	
    }
}
