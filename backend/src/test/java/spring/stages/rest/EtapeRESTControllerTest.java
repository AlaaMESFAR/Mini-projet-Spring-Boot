package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import spring.stages.model.Etape;

public class EtapeRESTControllerTest extends RESTTest {

    private String tokenTriki;
    private String tokenSami;

    @BeforeEach
    public void ouvrirLesTokens() throws Exception {
        tokenTriki = token("triki", "secret");
        tokenSami = token("sami", "secret");
    }

    @Test
    public void lesDeuxRolesVoientLesEtapes() throws Exception {
        envoyer(GET, "/api/etudiant/stage/etapes", null, tokenSami).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].libelle").value(etapesDeSami().get(0).getLibelle()));
        envoyer(GET, "/api/enseignant/stages/" + stageSami.getId() + "/etapes", null, tokenTriki)
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    public void declarerPuisValider() throws Exception {
        verifierErreur(valider(), 400, 0);
        declarer("{'pourcentage':99}").andExpect(status().isOk());
        verifierErreur(valider(), 400, 0);

        declarer("{'pourcentage':100,'commentaire':'Fini'}").andExpect(status().isOk())
                .andExpect(jsonPath("$.pourcentage").value(100))
                .andExpect(jsonPath("$.commentaire").value("Fini"));
        valider().andExpect(status().isOk()).andExpect(jsonPath("$.validee").value(true));

        // A validated step never changes again
        verifierErreur(declarer("{'pourcentage':50}"), 400, 0);
        verifierErreur(valider(), 400, 0);
        assertEquals(100, etape().getPourcentage());
    }

    @Test
    public void lesDonneesInvalides() throws Exception {
        for (String corps : new String[] { "{'pourcentage':150}", "{'pourcentage':-1}", "{}",
                "{'pourcentage':10,'commentaire':'" + "x".repeat(501) + "'}" }) {
            verifierErreur(declarer(corps), 400, 1);
        }
        verifierErreur(declarer("{'pourcentage':'abc'}"), 400, 0);
        assertEquals(0, etape().getPourcentage());
    }

    @Test
    public void lesChampsInterditsSontIgnores() throws Exception {
        Long idLeila = etapeService.listerPourEtudiant("leila").get(0).getId();

        declarer("{'pourcentage':100,'validee':true,'libelle':'X','id':" + idLeila + ",'stage':{'id':"
                + stageLeila.getId() + "}}").andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(etape().getId()))
                .andExpect(jsonPath("$.validee").value(false));
        assertTrue(!etape().getLibelle().equals("X"));
        assertEquals(stageSami.getId(), etape().getStage().getId());
        assertEquals(0, etapeService.listerPourEtudiant("leila").get(0).getPourcentage());
    }

    @Test
    public void etapeIntrouvable() throws Exception {
        verifierErreur(envoyer(PUT, "/api/etudiant/etapes/999999", "{'pourcentage':10}", tokenSami), 404, 0);
        verifierErreur(envoyer(PUT, "/api/enseignant/etapes/999999/validation", null, tokenTriki), 404, 0);
    }

    private Etape etape() {
        return etapesDeSami().get(0);
    }

    private ResultActions declarer(String corps) throws Exception {
        return envoyer(PUT, "/api/etudiant/etapes/" + etape().getId(), corps, tokenSami);
    }

    private ResultActions valider() throws Exception {
        return envoyer(PUT, "/api/enseignant/etapes/" + etape().getId() + "/validation", null, tokenTriki);
    }
}
