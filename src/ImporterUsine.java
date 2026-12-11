



import java.io.File;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.*;

public class ImporterUsine {

    private static final Logger LOGGER = Logger.getLogger(ImporterUsine.class.getName());

    public static List<Projet> creerProjets(String chemin) {

        List<Projet> projets = new ArrayList<>();

        try {
            File fichier = new File(chemin);

            DocumentBuilderFactory usine = DocumentBuilderFactory.newInstance();

            DocumentBuilder builder = usine.newDocumentBuilder();
            Document document = builder.parse(fichier);

            document.getDocumentElement().normalize();

            NodeList listeProjets =
                    document.getElementsByTagName("projet");

            for (int i = 0; i < listeProjets.getLength(); i++) {

                Element element = (Element) listeProjets.item(i);

                String nom = element.getElementsByTagName("nom")
                        .item(0).getTextContent();

                LocalDate dateDebut = LocalDate.parse(
                        element.getElementsByTagName("DateDebut")
                                .item(0).getTextContent());

                LocalDate dateFin = LocalDate.parse(
                        element.getElementsByTagName("DateFin")
                                .item(0).getTextContent());

                Projet projet = new Projet(nom, dateDebut, dateFin);

                Map<String, Equipe> equipesMap = new HashMap<>();

                NodeList listeEquipes =
                        element.getElementsByTagName("equipe");

                for (int j = 0; j < listeEquipes.getLength(); j++) {

                    Element equipeElement =
                            (Element) listeEquipes.item(j);

                    String nomEquipe =
                            equipeElement.getElementsByTagName("nomEquipe")
                                    .item(0).getTextContent();

                    int nombreEquipe = Integer.parseInt(
                            equipeElement.getElementsByTagName("NombreEquipe")
                                    .item(0).getTextContent());

                    Equipe equipe = new Equipe(nomEquipe, nombreEquipe);

                    projet.getEquipes().add(equipe);
                    equipesMap.put(nomEquipe, equipe);
                }

                NodeList listeTaches =
                        element.getElementsByTagName("tache");

                for (int j = 0; j < listeTaches.getLength(); j++) {

                    Element tacheElement =
                            (Element) listeTaches.item(j);

                    String intitule =
                            tacheElement.getElementsByTagName("intitule")
                                    .item(0).getTextContent();

                    int duree = Integer.parseInt(
                            tacheElement.getElementsByTagName("duree")
                                    .item(0).getTextContent());

                    boolean estTermine = Boolean.parseBoolean(
                            tacheElement.getElementsByTagName("estTermine")
                                    .item(0).getTextContent());

                    String nomEquipeAffectee =
                            tacheElement.getElementsByTagName("equipeAffectee")
                                    .item(0).getTextContent();

                    Equipe equipeAffectee =
                            equipesMap.get(nomEquipeAffectee);

                    if (equipeAffectee == null) {
                        throw new Exception(
                                "Equipe introuvable : " + nomEquipeAffectee);
                    }

                    Tache tache = new Tache(
                            intitule, duree, estTermine, equipeAffectee);

                    projet.getTaches().add(tache);
                }

                projets.add(projet);
            }

        } catch (Exception e) {
            LOGGER.warning("Erreur XML : " + e.getMessage());
        }

        return projets;
    }
}


