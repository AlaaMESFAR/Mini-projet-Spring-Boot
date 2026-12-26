package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import spring.stages.DonneesInitiales;
import spring.stages.service.ServiceTest;

// Login for the controller tests. Accounts of ServiceTest: teacher "triki", student "sami",
// password "secret".
@AutoConfigureMockMvc
public abstract class ControllerTest extends ServiceTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected DonneesInitiales donneesInitiales;

    @Value("${ADMIN_PASSWORD}")
    protected String motDePasseAdmin;

    @BeforeEach
    public void enregistrerLesComptes() {
        donneesInitiales.run();
        relireDepuisMySQL();
    }

    protected MockHttpSession sessionAdmin() throws Exception {
        return session("admin", motDePasseAdmin);
    }

    protected ResultActions seConnecter(String username, String motDePasse) throws Exception {
        return mockMvc.perform(post("/login").param("username", username).param("password", motDePasse));
    }

    protected MockHttpSession session(String username, String motDePasse) throws Exception {
        return (MockHttpSession) seConnecter(username, motDePasse)
                .andExpect(redirectedUrl("/accueil"))
                .andReturn().getRequest().getSession();
    }

    // A teacher and a student must be refused on every page of this admin controller
    protected void verifierReserveAdmin(String base) throws Exception {
        for (String username : new String[] { "triki", "sami" }) {
            MockHttpSession session = session(username, "secret");
            for (String page : new String[] { "/index", "/form", "/edit?id=1" }) {
                mockMvc.perform(get(base + page).session(session)).andExpect(status().isForbidden());
            }
            for (String action : new String[] { "/save", "/update", "/delete" }) {
                mockMvc.perform(post(base + action).session(session)
                        .param("id", "1").param("page", "0").param("motCle", "").param("motDePasse", ""))
                        .andExpect(status().isForbidden());
            }
        }
    }

    // Page numbers that do not exist must show an existing page
    protected void verifierPagesInexistantes(String base, String attendu) throws Exception {
        MockHttpSession admin = sessionAdmin();
        for (String page : new String[] { "-1", "50", "2147483647" }) {
            mockMvc.perform(get(base + "/index?page=" + page).session(admin))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString(attendu)));
        }
        mockMvc.perform(get(base + "/index?page=3&motCle=introuvable").session(admin))
                .andExpect(status().isOk());
    }

    // The redirection after deleting the only item of the second page
    protected void verifierSuppressionDerniereLigne(String base, Long id, String attendu) throws Exception {
        MockHttpSession admin = sessionAdmin();
        String retour = mockMvc.perform(post(base + "/delete").session(admin)
                .param("id", "" + id).param("page", "1").param("motCle", ""))
                .andReturn().getResponse().getRedirectedUrl();
        relireDepuisMySQL();

        mockMvc.perform(get(base + "/" + retour).session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(attendu)));
    }
}
