public class VisiteurHierarchique implements Visiteur {

	private StringBuilder texte = new StringBuilder();
	private Projet projetCourant;

	public String getTexte() {
		return texte.toString();
	}

	@Override
	public void agitSur(Projet p) {
		projetCourant = p;
		texte.append("Projet : " + p.getNom() + " [" + p.getDateDebut() + " -> " + p.getDateFin() + "]\n");

		for (Equipe e : p.getEquipes()) {
			e.applique(this);
		}
	}

	@Override
	public void agitSur(Equipe e) {
		texte.append("    Equipe : " + e.getnomEquipe() + " (" + e.getNombreEquipe() + " personnes)\n");

		// seulement les tâches affectées à cette équipe
		for (Tache t : projetCourant.getTaches()) {
			if (t.getEquipeAffectee() == e) {
				t.applique(this);
			}
		}
	}

	@Override
	public void agitSur(Tache t) {
		String etat = "en cours";
		if (t.isEstTermine()) {
			etat = "terminée";
		}
		texte.append("        Tache : " + t.getIntitule() + " (" + t.getDuree() + " jours, " + etat + ")\n");
	}
}
