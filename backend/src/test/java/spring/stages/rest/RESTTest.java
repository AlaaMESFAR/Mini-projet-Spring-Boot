package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import spring.stages.controller.ControllerTest;

// Sends JSON requests with a token. Every answer is checked: it must never contain a password.
public abstract class RESTTest extends ControllerTest {

    protected String token(String username, String motDePasse) throws Exception {
        String corps = "{'username':'" + username + "','password':'" + motDePasse + "'}";
        return lire(mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(corps.replace("'", "\""))).andExpect(status().isOk()), "$.token");
    }

    protected ResultActions envoyer(HttpMethod methode, String url, String corps, String token) throws Exception {
        MockHttpServletRequestBuilder requete = request(methode, url);
        if (token != null) {
            requete.header("Authorization", "Bearer " + token);
        }
        if (corps != null) {
            requete.contentType(MediaType.APPLICATION_JSON).content(corps.replace("'", "\""));
        }
        ResultActions reponse = mockMvc.perform(requete);
        relireDepuisMySQL();

        String texte = texte(reponse);
        assertFalse(texte.contains("password"));
        assertFalse(texte.contains("$2a$"));
        return reponse;
    }

    protected <T> T lire(ResultActions reponse, String chemin) throws Exception {
        return JsonPath.read(texte(reponse), chemin);
    }

    protected void verifierErreur(ResultActions reponse, int code, int nombreDeChamps) throws Exception {
        reponse.andExpect(status().is(code))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.erreurs.length()").value(nombreDeChamps));
    }

    private String texte(ResultActions reponse) throws Exception {
        return reponse.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
