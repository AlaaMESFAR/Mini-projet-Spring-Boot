package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import spring.stages.model.Etape;

public class StageRESTControllerTest extends RESTTest {

    private static final String BASE = "/api/admin/stages";

    private String admin;

    @BeforeEach
    public void ouvrirLeToken() throws Exception {
        admin = token("admin", motDePasseAdmin);
    }

    @Test
    public void ajouterTrouverModifierEtSupprimer() throws Exception {
        Long idNouveau = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();
        String url = "/" + lire(appeler(POST, "", stage("Robotique", "2027-02-01", "2027-06-30", idNouveau))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dateDebut").value("2027-02-01")), "$.id");
        assertEquals(4, etapeService.listerPourEtudiant("nouveau").size());

        appeler(GET, url, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.dateDebut").value("2027-02-01"))
                .andExpect(jsonPath("$.dateFin").value("2027-06-30"))
                .andExpect(jsonPath("$.etudiantNom").value("Prenom nouveau"))
                .andExpect(jsonPath("$.entrepriseNom").value("Sofrecom"))
                .andExpect(jsonPath("$.enseignantNom").value("Prenom triki"))
                .andExpect(jsonPath("$.termine").value(false));

        // The student never changes
        appeler(PUT, url, stage("Drones", "2027-03-01", "2027-07-31", sami.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Drones"))
                .andExpect(jsonPath("$.etudiantId").value(idNouveau));

        appeler(DELETE, url, null).andExpect(status().isNoContent());
        verifierErreur(appeler(GET, url, null), 404, 0);
        assertEquals(8, compter("Etape"));
    }

    @Test
    public void lister() throws Exception {
        appeler(GET, "", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
        appeler(GET, "?motCle=introuvable", null).andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    public void lesErreurs() throws Exception {
        Long idNouveau = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();
        String bon = stage("Robotique", "2027-02-01", "2027-06-30", idNouveau);

        verifierErreur(appeler(POST, "", "{'sujet':''}"), 400, 3);
        verifierErreur(appeler(PUT, "/" + stageSami.getId(), "{'sujet':''}"), 400, 3);
        verifierErreur(appeler(POST, "", bon.replace("2027-02-01", "2027-02-30")), 400, 0);
        verifierErreur(appeler(POST, "", stage("R", "2027-06-30", "2027-02-01", idNouveau)), 400, 0);
        verifierErreur(appeler(POST, "", stage("R", "2027-02-01", "2027-06-30", sami.getId())), 400, 0);
        verifierErreur(appeler(POST, "", "{'sujet':'R','dateDebut':'2027-02-01','dateFin':'2027-06-30'}"), 400, 0);
        verifierErreur(appeler(POST, "", stage("R", "2027-02-01", "2027-06-30", 999999L)), 404, 0);
        verifierErreur(appeler(PUT, "/999999", bon), 404, 0);
        verifierErreur(appeler(DELETE, "/999999", null), 404, 0);
        assertEquals(2, compter("Stage"));
    }

    @Test
    public void statistiques() throws Exception {
        for (Etape etape : etapesDeSami()) {
            etapeService.declarerAvancement(etape.getId(), 100, "", "sami");
            etapeService.valider(etape.getId(), "triki");
        }
        relireDepuisMySQL();

        envoyer(GET, "/api/admin/statistiques", null, admin).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.enCours").value(1))
                .andExpect(jsonPath("$.termines").value(1))
                .andExpect(jsonPath("$.parEntreprise[0].nom").value("Sofrecom"))
                .andExpect(jsonPath("$.parEntreprise[0].nombre").value(2))
                .andExpect(jsonPath("$.parEnseignant.length()").value(2));
    }

    private String stage(String sujet, String debut, String fin, Long etudiantId) {
        return "{'sujet':'" + sujet + "','dateDebut':'" + debut + "','dateFin':'" + fin + "','etudiantId':"
                + etudiantId + ",'entrepriseId':" + entreprise.getId() + "}";
    }

    private ResultActions appeler(HttpMethod methode, String url, String corps) throws Exception {
        return envoyer(methode, BASE + url, corps, admin);
    }
}
