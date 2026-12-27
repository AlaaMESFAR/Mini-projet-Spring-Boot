package spring.stages.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// Errors that happen before a controller method is called: always JSON, even in a browser
public class ErreurAPITest extends RESTTest {

    private static final String NAVIGATEUR = "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8";

    private String admin;

    @BeforeEach
    public void ouvrirLeToken() throws Exception {
        admin = token("admin", motDePasseAdmin);
    }

    @Test
    public void unCorpsQuiNestPasDuJsonDonne415() throws Exception {
        verifier(post("/api/admin/entreprises").contentType(MediaType.TEXT_PLAIN).content("nom=Vermeg"), 415);
        verifier(put("/api/admin/entreprises/" + entreprise.getId())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).content("nom=Vermeg"), 415);
        verifier(post("/api/auth/login").contentType(MediaType.TEXT_PLAIN).content("admin"), 415);
    }

    @Test
    public void uneAdresseInconnueDonne404() throws Exception {
        for (String url : new String[] { "/api", "/api/nimporte", "/api/admin/nimporte" }) {
            verifier(get(url), 404);
        }
    }

    @Test
    public void uneMauvaiseMethodeDonne405() throws Exception {
        verifier(post("/api/admin/statistiques"), 405);
        verifier(get("/api/auth/login"), 405);
    }

    @Test
    public void uneReponseImpossibleEnHtmlDonne406() throws Exception {
        verifierErreur(mockMvc.perform(get("/api/admin/entreprises").accept(MediaType.TEXT_HTML)
                .header("Authorization", "Bearer " + admin)), 406, 0);
    }

    @Test
    public void uneAdresseSuspecteDonne400() throws Exception {
        verifierErreur(mockMvc.perform(get(URI.create("/api/admin//entreprises"))), 400, 0);
        mockMvc.perform(get(URI.create("/admin//entreprises"))).andExpect(status().isBadRequest())
                .andExpect(content().string(""));
    }

    // The pages keep their own errors
    @Test
    public void lesPagesNeSontPasConcernees() throws Exception {
        mockMvc.perform(get("/nimporte").session(sessionAdmin())).andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }

    // The same answer for Angular, a browser, and a client that accepts only HTML
    private void verifier(MockHttpServletRequestBuilder requete, int code) throws Exception {
        for (String accept : new String[] { "application/json", NAVIGATEUR, "text/html" }) {
            verifierErreur(mockMvc.perform(requete.with(r -> {
                r.removeHeader("Accept");
                r.addHeader("Accept", accept);
                r.removeHeader("Authorization");
                r.addHeader("Authorization", "Bearer " + admin);
                return r;
            })), code, 0);
        }
    }
}
