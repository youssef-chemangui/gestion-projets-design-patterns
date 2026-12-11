
public class Equipe implements ElementVisitable {
	private String nomEquipe;
	private int NombreEquipe;
	
	public Equipe(String nomEquipe,int NombreEquipe) {
		this.nomEquipe = nomEquipe;
		this.NombreEquipe = NombreEquipe;
	}

	public String getnomEquipe() {
		return nomEquipe;
	}

	public void setnomEquipe(String nomEquipe) {
		this.nomEquipe = nomEquipe;
	}

	public int getNombreEquipe() {
		return NombreEquipe;
	}

	public void setNombreEquipe(int NombreEquipe) {
		this.NombreEquipe = NombreEquipe;
	}
	

	@Override
	public void applique(Visiteur v) {
		// TODO Auto-generated method stub
		v.agitSur(this);	
		
	}
	
}
