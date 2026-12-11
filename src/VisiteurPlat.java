public class VisiteurPlat implements Visiteur {

	private StringBuilder texte = new StringBuilder();

	public String getTexte() {
		return texte.toString();
	}

	@Override
	public void agitSur(Projet p) {
		for (Tache t : p.getTaches()) {
			String nomEquipe = "aucune";
			if (t.getEquipeAffectee() != null) {
				nomEquipe = t.getEquipeAffectee().getnomEquipe();
			}
			String etat = "En cours";
			if (t.isEstTermine()) {
				etat = "Terminée";
			}

			texte.append("Tache : " + t.getIntitule()
					+ " | Projet : " + p.getNom()
					+ " | Equipe : " + nomEquipe
					+ " | Etat : " + etat + "\n");
		}
	}

	@Override
	public void agitSur(Equipe e) {
		// pas utilisé pour cet affichage
	}

	@Override
	public void agitSur(Tache t) {
		// pas utilisé : les tâches sont affichées dans agitSur(Projet)
	}
}
