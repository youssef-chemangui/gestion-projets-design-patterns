import java.time.LocalDate;

public class ProjetUsine {
	static int cpt = 0;

	public static Projet creeProjetVide(String nom, LocalDate DateDebut, LocalDate DateFin) {
		return new Projet(nom, DateDebut, DateFin);
	}

	public static Projet creeProjetStandard(String nom, LocalDate DateDebut, LocalDate DateFin,
			String nomEquipe, int NombreEquipe,
			String[] intitules, int[] durees, boolean[] estTermines) {
		cpt++;
		Projet p = new Projet(nom, DateDebut, DateFin);
		Equipe equipe = new Equipe(nomEquipe, NombreEquipe);
		p.getEquipes().add(equipe);

		for (int i = 0; i < intitules.length; i++) {
			String intitule = intitules[i];
			int duree = durees[i];
			boolean estTermine = estTermines[i];
			p.getTaches().add(new Tache(intitule, duree, estTermine, equipe));
		}
		return p;
	}

	public static int nb_projet_cree() {
		return cpt;
	}

	
}