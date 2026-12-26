package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

public class EntrepriseRESTControllerTest extends RESTTest {

    private static final String BASE = "/api/admin/entreprises";
    private static final String VERMEG =
            "{'nom':'Vermeg','adresse':'Tunis','email':'v@test.tn','telephone':'71000000'}";

    private String admin;

    @BeforeEach
    public void ouvrirLeToken() throws Exception {
        admin = token("admin", motDePasseAdmin);
    }

    @Test
    public void ajouterTrouverModifierEtSupprimer() throws Exception {
        String url = "/" + lire(appeler(POST, "", VERMEG).andExpect(status().isCreated()), "$.id");

        appeler(GET, url, null).andExpect(status().isOk()).andExpect(jsonPath("$.adresse").value("Tunis"));
        appeler(PUT, url, "{'nom':'Vermeg 2','id':" + entreprise.getId() + "}").andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Vermeg 2"));
        appeler(DELETE, url, null).andExpect(status().isNoContent());
        verifierErreur(appeler(GET, url, null), 404, 0);
        assertEquals("Sofrecom", entrepriseService.trouver(entreprise.getId()).getNom());
    }

    @Test
    public void lister() throws Exception {
        appeler(GET, "?motCle=Sof", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nom").value("Sofrecom"));
        appeler(GET, "?motCle=introuvable", null).andExpect(jsonPath("$.content.length()").value(0));
        appeler(GET, "/tous", null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    public void lesErreurs() throws Exception {
        verifierErreur(appeler(POST, "", "{'nom':' ','email':'x'}"), 400, 2);
        verifierErreur(appeler(PUT, "/" + entreprise.getId(), "{}"), 400, 1);
        verifierErreur(appeler(DELETE, "/" + entreprise.getId(), null), 400, 0);
        verifierErreur(appeler(PUT, "/999999", VERMEG), 404, 0);
        verifierErreur(appeler(DELETE, "/999999", null), 404, 0);
    }

    // Both interfaces use the same services, so they show the same data
    @Test
    public void lapiEtLesPagesMontrentLesMemesDonnees() throws Exception {
        appeler(POST, "", VERMEG);
        mockMvc.perform(get("/admin/entreprises/index").session(sessionAdmin()))
                .andExpect(content().string(containsString("Vermeg")));

        mockMvc.perform(post("/admin/entreprises/save").session(sessionAdmin()).param("nom", "Telnet"))
                .andExpect(redirectedUrl("index"));
        appeler(GET, "?motCle=Telnet", null).andExpect(jsonPath("$.content.length()").value(1));
    }

    private ResultActions appeler(HttpMethod methode, String url, String corps) throws Exception {
        return envoyer(methode, BASE + url, corps, admin);
    }
}
