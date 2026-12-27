package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Meetings, observations and deliverables: what the teacher and the student write
public class EchangeRESTControllerTest extends RESTTest {

    private static final String REUNION = "{'date':'2027-03-15','sujet':'Point 1','compteRendu':'RAS'}";

    private String tokenTriki;
    private String tokenSami;

    @BeforeEach
    public void ouvrirLesTokens() throws Exception {
        tokenTriki = token("triki", "secret");
        tokenSami = token("sami", "secret");
    }

    @Test
    public void reunions() throws Exception {
        String liste = "/api/enseignant/stages/" + stageSami.getId() + "/reunions";
        String url = "/api/enseignant/reunions/" + lire(envoyer(POST, liste, REUNION, tokenTriki)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.date").value("2027-03-15")), "$.id");

        envoyer(PUT, url, REUNION.replace("Point 1", "Point 2"), tokenTriki).andExpect(status().isOk());
        envoyer(GET, liste, null, tokenTriki).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].date").value("2027-03-15"))
                .andExpect(jsonPath("$[0].sujet").value("Point 2"));
        verifierErreur(envoyer(POST, liste, "{}", tokenTriki), 400, 2);
        verifierErreur(envoyer(PUT, url, "{'sujet':''}", tokenTriki), 400, 2);

        envoyer(DELETE, url, null, tokenTriki).andExpect(status().isNoContent());
        verifierErreur(envoyer(DELETE, url, null, tokenTriki), 404, 0);
        verifierErreur(envoyer(PUT, url, REUNION, tokenTriki), 404, 0);
        verifierErreur(envoyer(POST, "/api/enseignant/stages/999999/reunions", REUNION, tokenTriki), 404, 0);
    }

    @Test
    public void letudiantNaPasDeReunions() throws Exception {
        verifierErreur(envoyer(GET, "/api/etudiant/stage/reunions", null, tokenSami), 404, 0);
        verifierErreur(envoyer(GET, "/api/etudiant/reunions", null, tokenSami), 404, 0);
    }

    @Test
    public void observations() throws Exception {
        String url = "/api/enseignant/stages/" + stageSami.getId() + "/observations";
        envoyer(POST, url, "{'contenu':'Bon travail','recommandation':'Tester','date':'2001-01-01'}", tokenTriki)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.date").value(LocalDate.now().toString()));

        envoyer(GET, url, null, tokenTriki).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        envoyer(GET, "/api/etudiant/stage/observations", null, tokenSami).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contenu").value("Bon travail"))
                .andExpect(jsonPath("$[0].date").value(LocalDate.now().toString()));
        verifierErreur(envoyer(POST, url, "{'contenu':' '}", tokenTriki), 400, 1);
        verifierErreur(envoyer(POST, "/api/etudiant/stage/observations", "{'contenu':'x'}", tokenSami), 405, 0);
    }

    @Test
    public void livrables() throws Exception {
        String url = "/api/etudiant/stage/livrables";
        // The stage id is ignored: the deliverable always goes to the stage of the student
        envoyer(POST, url, "{'titre':'Rapport','lien':'https://test.tn/r.pdf','dateDepot':'2001-01-01','stageId':"
                + stageLeila.getId() + ",'stage':{'id':" + stageLeila.getId() + "}}", tokenSami)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dateDepot").value(LocalDate.now().toString()));

        envoyer(GET, url, null, tokenSami).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        envoyer(GET, "/api/enseignant/stages/" + stageSami.getId() + "/livrables", null, tokenTriki)
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].titre").value("Rapport"));
        envoyer(GET, url, null, token("leila", "secret")).andExpect(jsonPath("$.length()").value(0));

        for (String lien : new String[] { "javascript:alert(1)", "JAVASCRIPT:alert(1)", "data:text/html,x" }) {
            verifierErreur(envoyer(POST, url, "{'titre':'R','lien':'" + lien + "'}", tokenSami), 400, 1);
        }
        verifierErreur(envoyer(POST, url, "{'titre':''}", tokenSami), 400, 1);
        assertEquals(1, compter("Livrable"));
    }
}
