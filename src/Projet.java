import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Projet implements ElementVisitable {
	private String nom;
	private LocalDate DateDebut;
	private LocalDate DateFin;
	private List<Equipe> equipes = new ArrayList<>();
	private List<Tache> taches = new ArrayList<>();
	
	public Projet(String nom,LocalDate DateDebut,LocalDate DateFin) {
		this.nom = nom;
		this.DateDebut=DateDebut;
		this.DateFin=DateFin;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public LocalDate getDateDebut() {
		return DateDebut;
	}

	public void setDateDebut(LocalDate DateDebut) {
		this.DateDebut = DateDebut;
	}

	public LocalDate getDateFin() {
		return DateFin;
	}

	public void setDateFin(LocalDate DateFin) {
		this.DateFin = DateFin;
	}

	public List<Equipe> getEquipes() {
		return equipes;
	}

	public void setEquipes(List<Equipe> equipes) {
		this.equipes = equipes;
	}

	public List<Tache> getTaches() {
		return taches;
	}

	public void setTaches(List<Tache> taches) {
		this.taches = taches;
	}
	
	public void ajouterTache(Tache t) {
	    taches.add(t);
	}

	public void supprimerTache(String intitule) {
	    for (int i = 0; i < taches.size(); i++) {
	        if (taches.get(i).getIntitule().equals(intitule)) {
	            taches.remove(i);
	            return;
	        }
	    }
	}

	@Override
	public void applique(Visiteur v) {
		// TODO Auto-generated method stub
		v.agitSur(this);		
	}

	public Equipe ConsulterEquipe(String nomEquipe) {
		// TODO Auto-generated method stub
		for (Equipe e : equipes) {
			if (e.getnomEquipe().equals(nomEquipe)) {
				return e;
			}
		}
		return null;
	}
}

