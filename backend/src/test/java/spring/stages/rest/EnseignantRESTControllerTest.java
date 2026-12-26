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

import spring.stages.model.Enseignant;

public class EnseignantRESTControllerTest extends RESTTest {

    private static final String BASE = "/api/admin/enseignants";
    private static final String ZIED =
            "{'nom':'Zied','prenom':'P','email':'zied@test.tn','username':'zied','password':'secret'}";

    private String admin;

    @BeforeEach
    public void ouvrirLeToken() throws Exception {
        admin = token("admin", motDePasseAdmin);
    }

    @Test
    public void ajouterTrouverModifierEtSupprimer() throws Exception {
        String url = "/" + lire(appeler(POST, "", ZIED).andExpect(status().isCreated()), "$.id");
        token("zied", "secret");

        appeler(GET, url, null).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("zied@test.tn"));
        appeler(PUT, url, ZIED.replace("'Zied'", "'Zed'").replace("'secret'", "''")).andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Zed"));
        token("zied", "secret");
        appeler(DELETE, url, null).andExpect(status().isNoContent());
        verifierErreur(appeler(GET, url, null), 404, 0);
    }

    @Test
    public void lister() throws Exception {
        appeler(GET, "?motCle=tri", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].nom").value("triki"))
                .andExpect(jsonPath("$.totalPages").value(1));
        appeler(GET, "/tous", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void lesErreurs() throws Exception {
        verifierErreur(appeler(POST, "", "{}"), 400, 3);
        verifierErreur(appeler(PUT, "/" + triki.getId(), "{}"), 400, 3);
        verifierErreur(appeler(POST, "", ZIED.replace("'zied'", "'triki'")), 400, 0);
        verifierErreur(appeler(DELETE, "/" + triki.getId(), null), 400, 0);
        verifierErreur(appeler(PUT, "/999999", ZIED), 404, 0);
        verifierErreur(appeler(DELETE, "/999999", null), 404, 0);
        assertEquals(2, compter("Enseignant"));
    }

    private ResultActions appeler(HttpMethod methode, String url, String corps) throws Exception {
        return envoyer(methode, BASE + url, corps, admin);
    }
}
