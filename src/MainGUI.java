import javax.swing.SwingUtilities;

// Lance l'application graphique (le Main contient les tests console)
public class MainGUI {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                GestionProjet gestion = new GestionProjet();
                ControleurProjet controleur = new ControleurProjet(gestion);

                gestion.importerProjets("src/projets.xml");

                new VueListeProjets(gestion, controleur);
            }
        });
    }
}
