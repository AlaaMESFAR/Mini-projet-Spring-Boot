package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import spring.stages.model.Etape;
import spring.stages.model.Reunion;
import spring.stages.service.IReunionService;

// Every endpoint of the teacher and student API: token, role, and owner of the data
public class AccesRESTSuiviTest extends RESTTest {

    private static final String REUNION = "{'date':'2027-03-15','sujet':'Pirate'}";

    @Autowired
    private IReunionService reunionService;

    private Reunion reunionLeila;
    private Etape etapeLeila;

    @BeforeEach
    public void remplirLeStageDeLeila() {
        reunionLeila = reunionService.ajouter(stageLeila.getId(), new Reunion(new Date(), "Avec Leila", "", null),
                "autre");
        etapeLeila = etapeService.listerPourEtudiant("leila").get(0);
        etapeService.declarerAvancement(etapeLeila.getId(), 100, "", "leila");
        relireDepuisMySQL();
    }

    @Test
    public void unEnseignantNaAccesARienChezUnAutre() throws Exception {
        verifierEnseignant("{'date':'2027-03-15','sujet':'Pirate','contenu':'Pirate'}", token("triki", "secret"), 403);
        verifierRienNaChange();
    }

    @Test
    public void unEtudiantNeModifiePasLetapeDunAutre() throws Exception {
        verifierErreur(envoyer(PUT, "/api/etudiant/etapes/" + etapeLeila.getId(), "{'pourcentage':5}",
                token("sami", "secret")), 403, 0);
        verifierRienNaChange();
    }

    // The JSON is invalid on purpose: the role is checked first
    @Test
    public void sansTokenOuAvecUnMauvaisRole() throws Exception {
        String admin = token("admin", motDePasseAdmin);
        verifierEnseignant("{}", null, 401);
        verifierEnseignant("{}", admin, 403);
        verifierEnseignant("{}", token("leila", "secret"), 403);
        verifierEtudiant(null, 401);
        verifierEtudiant(admin, 403);
        verifierEtudiant(token("autre", "secret"), 403);
        verifierRienNaChange();
    }

    private void verifierEnseignant(String corps, String token, int code) throws Exception {
        String stage = "/api/enseignant/stages/" + stageLeila.getId();
        String reunion = "/api/enseignant/reunions/" + reunionLeila.getId();
        for (String fin : List.of("", "/etapes", "/livrables", "/reunions", "/observations")) {
            verifierErreur(envoyer(GET, stage + fin, null, token), code, 0);
        }
        verifierErreur(envoyer(POST, stage + "/reunions", corps, token), code, 0);
        verifierErreur(envoyer(POST, stage + "/observations", corps, token), code, 0);
        verifierErreur(envoyer(PUT, reunion, corps, token), code, 0);
        verifierErreur(envoyer(DELETE, reunion, null, token), code, 0);
        verifierErreur(envoyer(PUT, "/api/enseignant/etapes/" + etapeLeila.getId() + "/validation", null, token),
                code, 0);
    }

    private void verifierEtudiant(String token, int code) throws Exception {
        for (String fin : List.of("", "/etapes", "/livrables", "/observations")) {
            verifierErreur(envoyer(GET, "/api/etudiant/stage" + fin, null, token), code, 0);
        }
        verifierErreur(envoyer(POST, "/api/etudiant/stage/livrables", "{}", token), code, 0);
        verifierErreur(envoyer(PUT, "/api/etudiant/etapes/" + etapeLeila.getId(), "{}", token), code, 0);
    }

    private void verifierRienNaChange() {
        Etape etape = etapeService.listerPourEtudiant("leila").get(0);
        assertEquals(100, etape.getPourcentage());
        assertTrue(!etape.isValidee());
        assertEquals("Avec Leila", reunionService.trouver(reunionLeila.getId(), "autre").getSujet());
        assertEquals(1, compter("Reunion"));
        assertEquals(0, compter("Observation"));
        assertEquals(0, compter("Livrable"));
    }
}
