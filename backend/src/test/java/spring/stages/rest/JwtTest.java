package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import spring.stages.controller.ControllerTest;
import spring.stages.repository.UserRepository;

@ExtendWith(OutputCaptureExtension.class)
public class JwtTest extends ControllerTest {

    private static final String PROTEGE = "/api/test/enseignant";
    private static final String ANGULAR = "http://localhost:4200";
    private static final long UNE_HEURE = 60 * 60 * 1000;

    @Autowired
    private UserRepository userRepos;

    @Value("${JWT_SECRET}")
    private String secret;

    @Test
    public void unBonLoginDonneUnToken() throws Exception {
        login("triki", "secret")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("triki"))
                .andExpect(jsonPath("$.role").value("ENSEIGNANT"))
                .andExpect(jsonPath("$.password").doesNotExist());

        appeler(token("triki")).andExpect(status().isOk()).andExpect(content().string("triki"));
    }

    // MySQL ignores capital letters: the token must still contain the exact saved name
    @Test
    public void leTokenContientLeNomExact() throws Exception {
        login("TRIKI", "secret").andExpect(jsonPath("$.username").value("triki"));
        appeler(token("TRIKI")).andExpect(content().string("triki"));
    }

    @Test
    public void lesLoginsRefusesDonnentTousLaMemeReponse() throws Exception {
        String mauvais = refuser("sami", "faux");
        String inconnu = refuser("inconnu", "faux");
        userRepos.findById("sami").get().setActived(false);
        relireDepuisMySQL();
        String desactive = refuser("sami", "secret");

        assertTrue(mauvais.contains("incorrect"));
        assertEquals(mauvais, inconnu);
        assertEquals(mauvais, desactive);
    }

    @Test
    public void unLoginIncompletDonneUneErreurJson() throws Exception {
        verifierErreur(login("", ""), 400);
        for (String corps : new String[] { "", "pas du json", "{}" }) {
            verifierErreur(mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON).content(corps)), 400);
        }
    }

    @Test
    public void unTokenAbsentModifieOuExpireDonne401() throws Exception {
        String bon = token("triki");
        String[] parties = bon.split("\\.");
        String autreRole = Jwts.builder().setSubject("triki").claim("roles", "ADMIN").compact();
        String autreSecret = signer(new Date(System.currentTimeMillis() + UNE_HEURE), "x".repeat(40));
        String expire = signer(new Date(System.currentTimeMillis() - 1000), secret);

        verifierErreur(mockMvc.perform(get(PROTEGE)), 401);
        String[] mauvais = { "", "abc", bon + "x", parties[0] + "." + parties[1] + ".",
                parties[0] + "." + autreRole.split("\\.")[1] + "." + parties[2], autreRole, autreSecret, expire };
        for (String token : mauvais) {
            verifierErreur(appeler(token), 401);
        }
        appeler(signer(new Date(System.currentTimeMillis() + UNE_HEURE), secret)).andExpect(status().isOk());
    }

    @Test
    public void unMauvaisRoleDonne403() throws Exception {
        verifierErreur(appeler(token("sami")), 403);
    }

    @Test
    public void unTokenExpireNempechePasDeSeReconnecter() throws Exception {
        mockMvc.perform(post("/api/auth/login").header("Authorization", "Bearer abc")
                .contentType(MediaType.APPLICATION_JSON).content(corps("triki", "secret")))
                .andExpect(status().isOk());
    }

    @Test
    public void laSessionEtLeTokenNeSeMelangentPas() throws Exception {
        verifierErreur(mockMvc.perform(get(PROTEGE).session(session("triki", "secret"))), 401);

        mockMvc.perform(get("/enseignant/etudiants/index").header("Authorization", "Bearer " + token("triki")))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void lapiNeCreeAucuneSession() throws Exception {
        assertNull(login("triki", "secret").andReturn().getRequest().getSession(false));
        assertNull(appeler(token("triki")).andReturn().getRequest().getSession(false));
    }

    @Test
    public void seulAngularPeutAppelerLapi() throws Exception {
        preflight(PROTEGE, ANGULAR).andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ANGULAR));
        for (String origine : new String[] { "http://pirate.test", "http://localhost:3000",
                "https://localhost:4200" }) {
            preflight(PROTEGE, origine).andExpect(status().isForbidden())
                    .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        }
        // The pages have no CORS permission, even for Angular
        preflight("/accueil", ANGULAR).andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        // Angular can also read a 401
        mockMvc.perform(get(PROTEGE).header("Origin", ANGULAR)).andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", ANGULAR));
    }

    @Test
    public void menuAdviceNeConcernePasLapi() throws Exception {
        mockMvc.perform(get("/api/test/model").header("Authorization", "Bearer " + token("triki")))
                .andExpect(content().string("[]"));
    }

    @Test
    public void niTokenNiMotDePasseDansLeJournal(CapturedOutput journal) throws Exception {
        String token = token("triki");
        appeler(token);
        appeler(token + "x");
        login("triki", "MotDePasseFaux");
        login("", "MotDePasseSeul");

        assertFalse(journal.getAll().contains(token.substring(0, 30)));
        assertFalse(journal.getAll().contains("MotDePasseFaux"));
        assertFalse(journal.getAll().contains("MotDePasseSeul"));
    }

    private ResultActions login(String username, String motDePasse) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content(corps(username, motDePasse)));
    }

    private String corps(String username, String motDePasse) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + motDePasse + "\"}";
    }

    private String token(String username) throws Exception {
        MvcResult resultat = login(username, "secret").andExpect(status().isOk()).andReturn();
        return JsonPath.read(resultat.getResponse().getContentAsString(), "$.token");
    }

    private ResultActions appeler(String token) throws Exception {
        return mockMvc.perform(get(PROTEGE).header("Authorization", "Bearer " + token));
    }

    private String refuser(String username, String motDePasse) throws Exception {
        ResultActions reponse = login(username, motDePasse);
        verifierErreur(reponse, 401);
        return reponse.andReturn().getResponse().getContentAsString();
    }

    private void verifierErreur(ResultActions reponse, int code) throws Exception {
        reponse.andExpect(status().is(code))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    private String signer(Date expiration, String cle) {
        JwtBuilder token = Jwts.builder().setSubject("triki").claim("roles", "ENSEIGNANT").setExpiration(expiration);
        return token.signWith(Keys.hmacShaKeyFor(cle.getBytes(StandardCharsets.UTF_8))).compact();
    }

    private ResultActions preflight(String url, String origine) throws Exception {
        return mockMvc.perform(options(url).header("Origin", origine)
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "Authorization"));
    }
}
