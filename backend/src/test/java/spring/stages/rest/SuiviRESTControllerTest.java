package spring.stages.rest;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

public class SuiviRESTControllerTest extends RESTTest {

    private String tokenTriki;
    private String tokenSami;

    @BeforeEach
    public void ouvrirLesTokens() throws Exception {
        tokenTriki = token("triki", "secret");
        tokenSami = token("sami", "secret");
    }

    @Test
    public void lenseignantVoitSeulementSesEtudiants() throws Exception {
        envoyer(GET, "/api/enseignant/etudiants", null, tokenTriki).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("sami"))
                .andExpect(jsonPath("$[0].stageId").value(stageSami.getId()));
    }

    @Test
    public void lenseignantVoitLeStageDeSonEtudiant() throws Exception {
        envoyer(GET, "/api/enseignant/stages/" + stageSami.getId(), null, tokenTriki).andExpect(status().isOk())
                .andExpect(jsonPath("$.etudiantNom").value("Prenom sami"));
        verifierErreur(envoyer(GET, "/api/enseignant/stages/999999", null, tokenTriki), 404, 0);
        verifierErreur(envoyer(GET, "/api/enseignant/stages/abc", null, tokenTriki), 400, 0);
    }

    @Test
    public void letudiantVoitSonStage() throws Exception {
        envoyer(GET, "/api/etudiant/stage", null, tokenSami).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(stageSami.getId()));
    }

    @Test
    public void unEtudiantSansStageRecoit404() throws Exception {
        creerEtudiant("nouveau", triki);
        relireDepuisMySQL();
        String token = token("nouveau", "secret");

        for (String fin : new String[] { "", "/etapes", "/livrables", "/observations" }) {
            ResultActions reponse = envoyer(GET, "/api/etudiant/stage" + fin, null, token);
            verifierErreur(reponse, 404, 0);
            reponse.andExpect(jsonPath("$.message").value("Vous n'avez pas encore de stage"));
        }
        verifierErreur(envoyer(POST, "/api/etudiant/stage/livrables", "{'titre':'Rapport'}", token), 404, 0);
    }
}
