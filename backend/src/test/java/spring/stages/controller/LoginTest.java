package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import spring.stages.DonneesInitiales;
import spring.stages.model.User;
import spring.stages.repository.UserRepository;
import spring.stages.service.IUserService;
import spring.stages.service.ServiceTest;

// Uses the accounts of ServiceTest: teacher "triki" and student "sami", password "secret"
@AutoConfigureMockMvc
public class LoginTest extends ServiceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DonneesInitiales donneesInitiales;

    @Autowired
    private IUserService userService;

    @Autowired
    private UserRepository userRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${ADMIN_PASSWORD}")
    private String motDePasseAdmin;

    @BeforeEach
    public void enregistrerLesComptes() {
        donneesInitiales.run();
        relireDepuisMySQL();
    }

    @Test
    public void sansLoginOnEstRedirigeVersLogin() throws Exception {
        String[] pages = { "/", "/accueil", "/admin/accueil", "/enseignant/accueil", "/etudiant/accueil" };
        for (String page : pages) {
            mockMvc.perform(get(page))
                    .andExpect(status().isFound())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }

    @Test
    public void laPageDeLoginEstPublique() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/css/bootstrap.min.css")).andExpect(status().isOk());
    }

    @Test
    public void unBonLoginOuvreLaccueil() throws Exception {
        seConnecter("sami", "secret").andExpect(redirectedUrl("/accueil"));

        mockMvc.perform(get("/accueil").session(session("sami", "secret")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sami")));
    }

    // Same answer in both cases: nobody can guess which usernames exist
    @Test
    public void unMauvaisLoginNeDitPasSiLeCompteExiste() throws Exception {
        seConnecter("sami", "faux").andExpect(redirectedUrl("/login?error"));
        seConnecter("inconnu", "faux").andExpect(redirectedUrl("/login?error"));

        mockMvc.perform(get("/login?error"))
                .andExpect(content().string(containsString("utilisateur ou mot de passe incorrect")));
    }

    @Test
    public void unCompteDesactiveNePeutPasSeConnecter() throws Exception {
        userRepos.findById("sami").get().setActived(false);
        relireDepuisMySQL();

        seConnecter("sami", "secret").andExpect(redirectedUrl("/login?error"));
    }

    @Test
    public void chaqueRoleAccedeSeulementASonEspace() throws Exception {
        verifierEspaces(session("admin", motDePasseAdmin), 200, 403, 403);
        verifierEspaces(session("triki", "secret"), 403, 200, 403);
        verifierEspaces(session("sami", "secret"), 403, 403, 200);
    }

    @Test
    public void chaqueRoleVoitSeulementSonMenu() throws Exception {
        verifierMenu(session("admin", motDePasseAdmin), "/admin/", "/enseignant/", "/etudiant/");
        verifierMenu(session("triki", "secret"), "/enseignant/", "/admin/", "/etudiant/");
        verifierMenu(session("sami", "secret"), "/etudiant/", "/admin/", "/enseignant/");
    }

    @Test
    public void laDeconnexionFermeLaSession() throws Exception {
        MockHttpSession session = session("sami", "secret");

        mockMvc.perform(get("/logout").session(session)).andExpect(redirectedUrl("/login?logout"));

        assertTrue(session.isInvalid());
    }

    @Test
    public void ladminExistantNestPasRemplace() {
        userService.creerAdmin("admin", "un-autre-mot-de-passe");
        relireDepuisMySQL();

        User admin = userRepos.findById("admin").get();
        assertTrue(passwordEncoder.matches(motDePasseAdmin, admin.getPassword()));
        assertEquals(1, admin.getRoles().size());
        assertEquals("ADMIN", admin.getRoles().iterator().next().getRole());
    }

    private ResultActions seConnecter(String username, String motDePasse) throws Exception {
        return mockMvc.perform(post("/login").param("username", username).param("password", motDePasse));
    }

    private MockHttpSession session(String username, String motDePasse) throws Exception {
        return (MockHttpSession) seConnecter(username, motDePasse)
                .andExpect(redirectedUrl("/accueil"))
                .andReturn().getRequest().getSession();
    }

    private void verifierEspaces(MockHttpSession session, int admin, int enseignant, int etudiant)
            throws Exception {
        mockMvc.perform(get("/admin/accueil").session(session)).andExpect(status().is(admin));
        mockMvc.perform(get("/enseignant/accueil").session(session)).andExpect(status().is(enseignant));
        mockMvc.perform(get("/etudiant/accueil").session(session)).andExpect(status().is(etudiant));
    }

    private void verifierMenu(MockHttpSession session, String present, String absent1, String absent2)
            throws Exception {
        mockMvc.perform(get("/accueil").session(session))
                .andExpect(content().string(containsString("href=\"" + present)))
                .andExpect(content().string(not(containsString("href=\"" + absent1))))
                .andExpect(content().string(not(containsString("href=\"" + absent2))));
    }
}
