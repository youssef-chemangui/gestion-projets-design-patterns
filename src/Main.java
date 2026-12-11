import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        //testQ1();
        //testQ2();
        //testQ3();
        //testQ4();
        //testQ5();
        //testQ6();
        //testQ7();
    }

    // Question 1
    private static void testQ1() {

        System.out.println("===== Q1 : Factory =====");

        int avant = ProjetUsine.nb_projet_cree();

        Projet p = ProjetUsine.creeProjetStandard(
                "Site Web",
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 6, 30),
                "Equipe Alpha",
                3,
                new String[]{"spec", "dev", "tests"},
                new int[]{7, 7, 7},
                new boolean[]{false, false, false}
        );

        System.out.println("Projet : " + p.getNom());
        System.out.println("Nombre d'équipes : " + p.getEquipes().size());
        System.out.println("Nombre de tâches : " + p.getTaches().size());

        for (Tache t : p.getTaches()) {
            System.out.println(t.getIntitule() + " | " + t.getDuree()
                    + " jours | terminée : " + t.isEstTermine()
                    + " | équipe : " + t.getEquipeAffectee().getnomEquipe());
        }

        ProjetUsine.creeProjetStandard(
                "Autre",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 3, 1),
                "Equipe Beta",
                2,
                new String[]{"spec", "dev", "tests"},
                new int[]{7, 7, 7},
                new boolean[]{false, false, false}
        );

        int crees = ProjetUsine.nb_projet_cree() - avant;
        System.out.println("Projets créés : " + crees);
    }

    // Pour les tests de la question 2
    private static Projet creerProjet(String nom, LocalDate debut, LocalDate fin) {

        Projet p = new Projet(nom, debut, fin);
        Equipe alpha = new Equipe("Alpha", 3);

        p.getEquipes().add(alpha);
        p.getTaches().add(new Tache("dev", 5, false, alpha));

        return p;
    }

    // Question 2
    private static void testQ2() {

        System.out.println("===== Q2 : Vérification =====");

        ProjetVerification verificateur = new ProjetVerification();
        List<Projet> aucun = new ArrayList<>();

        LocalDate d = LocalDate.of(2026, 1, 1);
        LocalDate f = LocalDate.of(2026, 6, 1);

        System.out.println("\n1. Projet valide");
        afficherErreurs(verificateur.verifier(creerProjet("P1", d, f), aucun));

        System.out.println("\n2. Nom vide");
        afficherErreurs(verificateur.verifier(creerProjet("", d, f), aucun));

        System.out.println("\n3. Date de fin avant le début");
        afficherErreurs(verificateur.verifier(creerProjet("P3", f, d), aucun));

        System.out.println("\n4. Dates égales");
        afficherErreurs(verificateur.verifier(creerProjet("P4", d, d), aucun));

        System.out.println("\n5. Durée de tâche à 0");
        Projet p5 = creerProjet("P5", d, f);
        p5.getTaches().add(new Tache("tests", 0, false, p5.getEquipes().get(0)));
        afficherErreurs(verificateur.verifier(p5, aucun));

        System.out.println("\n6. Deux équipes avec le même nom");
        Projet p6 = creerProjet("P6", d, f);
        p6.getEquipes().add(new Equipe("Alpha", 2));
        afficherErreurs(verificateur.verifier(p6, aucun));

        System.out.println("\n7. Tâche avec une équipe qui n'existe pas dans le projet");
        Projet p7 = creerProjet("P7", d, f);
        p7.getTaches().add(new Tache("audit", 2, false, new Equipe("Zeta", 1)));
        afficherErreurs(verificateur.verifier(p7, aucun));

        System.out.println("\n8. Tâche sans équipe");
        Projet p8 = creerProjet("P8", d, f);
        p8.getTaches().add(new Tache("audit", 2, false, null));
        afficherErreurs(verificateur.verifier(p8, aucun));

        System.out.println("\n9. Projet null");
        afficherErreurs(verificateur.verifier((Projet) null, aucun));

        System.out.println("\n10. Projet avec un nom déjà utilisé");
        List<Projet> existants = new ArrayList<>();
        existants.add(creerProjet("P1", d, f));
        afficherErreurs(verificateur.verifier(creerProjet("P1", d, f), existants));
    }

    // Question 3
    private static void testQ3() {

        System.out.println("===== Q3 : Façade =====");

        GestionProjet gestion = new GestionProjet();

        System.out.println("\n1. Ajout de deux projets");

        gestion.ajouter(
                "Site Web",
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 6, 30),
                "Equipe Alpha",
                3,
                new String[]{"Maquette", "Développement", "Tests"},
                new int[]{5, 20, 10},
                new boolean[]{true, false, false}
        );
        afficherErreurs(gestion.getErreurs());

        gestion.ajouter(
                "Application Mobile",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 9, 15),
                "Equipe Beta",
                2,
                new String[]{"Conception", "Réalisation"},
                new int[]{8, 25},
                new boolean[]{false, false}
        );
        afficherErreurs(gestion.getErreurs());

        afficherProjets(gestion);

        System.out.println("\n2. Ajout d'un projet avec des dates invalides");

        gestion.ajouter(
                "Projet Invalide",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 1, 1),
                "Equipe Gamma",
                1,
                new String[]{"Tâche"},
                new int[]{3},
                new boolean[]{false}
        );

        afficherErreurs(gestion.getErreurs());
        System.out.println("Nombre de projets : " + gestion.getProjets().size());

        System.out.println("\n3. Ajout d'un projet déjà existant");

        gestion.ajouter(
                "Site Web",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 7, 1),
                "Equipe Alpha",
                1,
                new String[]{"Tâche"},
                new int[]{4},
                new boolean[]{false}
        );

        afficherErreurs(gestion.getErreurs());
        System.out.println("Nombre de projets : " + gestion.getProjets().size());

        System.out.println("\n4. Consultation");

        Projet trouve = gestion.consulter("Site Web");
        System.out.println("Site Web : " + (trouve != null ? "trouvé" : "introuvable"));

        System.out.println("Inconnu : " + (gestion.consulter("Inconnu") != null
                ? "trouvé" : "introuvable"));

        System.out.println("\n5. Modification valide");

        gestion.modifier(
                "Site Web",
                "Site Web V2",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 7, 31)
        );

        afficherErreurs(gestion.getErreurs());
        afficherProjets(gestion);

        System.out.println("\n6. Modification avec des dates invalides");

        gestion.modifier(
                "Site Web V2",
                "Site Web V3",
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2026, 1, 1)
        );

        afficherErreurs(gestion.getErreurs());
        afficherProjets(gestion);

        System.out.println("\n7. Renommer avec un nom déjà utilisé");

        gestion.modifier(
                "Site Web V2",
                "Application Mobile",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 7, 31)
        );

        afficherErreurs(gestion.getErreurs());
        afficherProjets(gestion);

        System.out.println("\n8. Suppression");

        gestion.supprimer("Application Mobile");
        afficherProjets(gestion);
    }

    // Question 4
    private static void testQ4() {

        System.out.println("===== Q4 : Import XML =====");

        GestionProjet gestion = new GestionProjet();

        System.out.println("\n1. Import du fichier XML");

        gestion.importerProjets("src/projets.xml");
        afficherErreurs(gestion.getErreurs());

        for (Projet p : gestion.getProjets()) {
            System.out.println(p.getNom() + " | équipes : "
                    + p.getEquipes().size() + " | tâches : "
                    + p.getTaches().size());
        }

        System.out.println("\n2. Import du même fichier");

        gestion.importerProjets("src/projets.xml");
        afficherErreurs(gestion.getErreurs());

        System.out.println("Nombre de projets : " + gestion.getProjets().size());

        System.out.println("\n3. Import d'un fichier qui n'existe pas");

        gestion.importerProjets("inexistant.xml");
        System.out.println("Nombre de projets : " + gestion.getProjets().size());
        
        System.out.println("\n4. Import du fichier XML contenant 2 projet au meme fichier");

        gestion.importerProjets("src/projets2.xml");
        afficherErreurs(gestion.getErreurs());

        for (Projet p : gestion.getProjets()) {
            System.out.println(p.getNom() + " | équipes : "
                    + p.getEquipes().size() + " | tâches : "
                    + p.getTaches().size());
        }
    }

    // Question 5
    private static void testQ5() {

        System.out.println("===== Q5 : Visiteurs =====");

        GestionProjet gestion = new GestionProjet();
        gestion.importerProjets("src/projets.xml");

        System.out.println("\nAffichage hiérarchique");
        System.out.println(gestion.afficherHierarchique());

        System.out.println("\nAffichage à plat");
        System.out.println(gestion.afficherPlat());
    }

    // Question 6
    private static void testQ6() {

        System.out.println("===== Q6 : Observer =====");

        GestionProjet gestion = new GestionProjet();
        ControleurProjet controleur = new ControleurProjet(gestion);

        gestion.importerProjets("src/projets.xml");

        VueListeProjets vueListe = new VueListeProjets(gestion, controleur);
        VueProjet vueProjet = new VueProjet(gestion, "Site Web", controleur);

        System.out.println("\n1. Ajout d'un projet");

        gestion.ajouter(
                "Projet Test",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 8, 1),
                "Equipe Delta",
                2,
                new String[]{"spec", "dev", "tests"},
                new int[]{7, 7, 7},
                new boolean[]{false, false, false}
        );

        System.out.println("\n2. Ajout du même projet");

        gestion.ajouter(
                "Projet Test",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 8, 1),
                "Equipe Delta",
                2,
                new String[]{"spec", "dev", "tests"},
                new int[]{7, 7, 7},
                new boolean[]{false, false, false}
        );

        afficherErreurs(gestion.getErreurs());

        System.out.println("\n3. Modification des dates de Site Web");

        gestion.modifier(
                "Site Web",
                "Site Web",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 7, 31)
        );

        System.out.println("\n4. Modification avec des dates invalides");

        gestion.modifier(
                "Site Web",
                "Site Web",
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2026, 1, 1)
        );

        afficherErreurs(gestion.getErreurs());

        System.out.println("\n5. Suppression de Projet Test");

        gestion.supprimer("Projet Test");
    }

    // Question 7
    private static void testQ7() {

        System.out.println("===== Q7 : MVC =====");

        GestionProjet gestion = new GestionProjet();
        ControleurProjet controleur = new ControleurProjet(gestion);

        gestion.importerProjets("src/projets.xml");

        VueListeProjets vueListe = new VueListeProjets(gestion, controleur);
        VueProjet vueProjet = new VueProjet(gestion, "Site Web", controleur);

        System.out.println("\n1. Ajout d'un projet depuis VueListe");

        vueListe.ajouterProjet(
                "Projet Test",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 8, 1),
                "Equipe Delta",
                2,
                new String[]{"spec", "dev", "tests"},
                new int[]{7, 7, 7},
                new boolean[]{false, false, false}
        );

        System.out.println("\n2. Ajout d'un doublon");

        vueListe.ajouterProjet(
                "Projet Test",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 8, 1),
                "Equipe Delta",
                2,
                new String[]{"spec", "dev", "tests"},
                new int[]{7, 7, 7},
                new boolean[]{false, false, false}
        );

        afficherErreurs(controleur.getErreurs());

        System.out.println("\n3. Vérification des projets");

        vueListe.verifierProjet("Projet Test");
        vueListe.verifierProjet("Inconnu");

        System.out.println("\n4. Ajout d'une tâche");

        vueProjet.ajouterTache("Déploiement", 3, "Equipe Alpha", false);

        System.out.println("\n5. Ajout d'une tâche avec durée 0");

        vueProjet.ajouterTache("Erreur", 0, "Equipe Alpha", false);
        afficherErreurs(controleur.getErreurs());

        System.out.println("\n6. Ajout d'une tâche avec une équipe inconnue");

        vueProjet.ajouterTache("Audit", 2, "Equipe Zeta", false);
        afficherErreurs(controleur.getErreurs());

        System.out.println("\n7. Suppression de la tâche");

        vueProjet.supprimerTache("Déploiement");

        System.out.println("\n8. Modification des dates");

        controleur.modifierProjet(
                "Site Web",
                "Site Web",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 7, 31)
        );

        System.out.println("\n9. Suppression du projet");

        vueListe.supprimerProjet("Projet Test");
    }
    // Affichage des erreurs
    private static void afficherErreurs(List<ProjetVerification.ErreurProjet> erreurs) {

        if (erreurs.isEmpty()) {
            System.out.println("Aucune erreur");
        } else {
            for (ProjetVerification.ErreurProjet e : erreurs) {
                System.out.println("Erreur : " + e);
            }
        }
    }

    // Affichage de la liste des projets
    private static void afficherProjets(GestionProjet gestion) {

        System.out.println("Projets :");

        for (Projet p : gestion.getProjets()) {
            System.out.println(p.getNom() + " | "
                    + p.getDateDebut() + " | "
                    + p.getDateFin());
        }
    }
}

