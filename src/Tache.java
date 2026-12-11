
public class Tache implements ElementVisitable {
	private String intitule;
	private int duree;
	private boolean estTermine;
	private Equipe equipeAffectee;
	
	public Tache(String intitule,int duree, boolean estTermine,Equipe equipeAffectee) {
		this.intitule = intitule;
        this.duree = duree;
        this.estTermine = estTermine;
        this.equipeAffectee = equipeAffectee;
	}

	public String getIntitule() {
		return intitule;
	}

	public void setIntitule(String intitule) {
		this.intitule = intitule;
	}

	public int getDuree() {
		return duree;
	}

	public void setDuree(int duree) {
		this.duree = duree;
	}

	public boolean isEstTermine() {
		return estTermine;
	}

	public void setEstTermine(boolean estTermine) {
		this.estTermine = estTermine;
	}

    public Equipe getEquipeAffectee() { 
    	return equipeAffectee; }
    public void setEquipeAffectee(Equipe equipeAffectee) { 
    	this.equipeAffectee = equipeAffectee; }

	@Override
	public void applique(Visiteur v) {
		// TODO Auto-generated method stub
		v.agitSur(this);	
		
	}



}
