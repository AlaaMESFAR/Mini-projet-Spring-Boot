package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import spring.stages.model.Etudiant;
import spring.stages.model.User;
import spring.stages.repository.UserRepository;

public class EtudiantControllerTest extends ControllerTest {

    private static final String BASE = "/admin/etudiants";

    @Autowired
    private UserRepository userRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockHttpSession admin;

    @BeforeEach
    public void ouvrirLaSession() throws Exception {
        admin = sessionAdmin();
    }

    @Test
    public void lesPagesInexistantesMontrentUnePageExistante() throws Exception {
        verifierPagesInexistantes(BASE, "sami@test.tn");
    }

    @Test
    public void supprimerLaDerniereLigneMontreLaPagePrecedente() throws Exception {
        for (int i = 1; i <= 4; i++) {
            creerEtudiant("etudiant" + i, triki);
        }
        Long id = creerEtudiant("zzz", triki).getId();
        relireDepuisMySQL();

        verifierSuppressionDerniereLigne(BASE, id, "sami@test.tn");
    }

    @Test
    public void unAjoutSansUsernameMontreUneErreur() throws Exception {
        mockMvc.perform(formulaire("/save", "Ali", "ali@test.tn", "secret"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sont obligatoires")))
                .andExpect(content().string(containsString("ali@test.tn")));
        assertEquals(2, compter("Etudiant"));
    }

    @Test
    public void reserveAladmin() throws Exception {
        verifierReserveAdmin(BASE);
        for (String username : new String[] { "triki", "sami" }) {
            MockHttpSession session = session(username, "secret");
            mockMvc.perform(get(BASE + "/affectation?id=1").session(session))
                    .andExpect(status().isForbidden());
            mockMvc.perform(post(BASE + "/affecter?id=1&enseignantId=1").session(session))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    public void listeParPagesDeSix() throws Exception {
        for (int i = 1; i <= 6; i++) {
            creerEtudiant("etudiant" + i, triki);
        }
        relireDepuisMySQL();

        // 8 students in alphabetical order: "sami" is on the second page
        mockMvc.perform(get(BASE + "/index").session(admin))
                .andExpect(content().string(containsString("etudiant1@test.tn")))
                .andExpect(content().string(not(containsString("sami@test.tn"))));
        mockMvc.perform(get(BASE + "/index?page=1").session(admin))
                .andExpect(content().string(containsString("sami@test.tn")))
                .andExpect(content().string(not(containsString("etudiant1@test.tn"))));
    }

    @Test
    public void chercherParNom() throws Exception {
        mockMvc.perform(get(BASE + "/index?motCle=sam").session(admin))
                .andExpect(content().string(containsString("sami@test.tn")))
                .andExpect(content().string(not(containsString("leila@test.tn"))));
    }

    @Test
    public void ajouterUnEtudiant() throws Exception {
        mockMvc.perform(formulaire("/save", "Ali", "ali@test.tn", "secret2").param("user.username", "ali"))
                .andExpect(redirectedUrl("index"))
                .andExpect(flash().attribute("message", "Étudiant ajouté"));
        relireDepuisMySQL();

        User user = userRepos.findById("ali").get();
        assertTrue(user.isActived());
        assertTrue(passwordEncoder.matches("secret2", user.getPassword()));
        assertEquals("ETUDIANT", user.getRoles().iterator().next().getRole());
    }

    @Test
    public void lesErreursSontAfficheesEtLaSaisieGardee() throws Exception {
        mockMvc.perform(formulaire("/save", "", "pas-un-email", "motdepasse-tape").param("user.username", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Prenom tape")))
                .andExpect(content().string(containsString("pas-un-email")))
                .andExpect(content().string(containsString("ne doit pas être vide")))
                .andExpect(content().string(containsString("adresse électronique")))
                .andExpect(content().string(not(containsString("motdepasse-tape"))));
        assertEquals(2, compter("Etudiant"));
    }

    @Test
    public void unUsernameOuUnEmailDejaUtiliseEstExplique() throws Exception {
        mockMvc.perform(formulaire("/save", "Ali", "ali@test.tn", "secret").param("user.username", "sami"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("utilisateur existe déjà")));
        // This email belongs to a teacher
        mockMvc.perform(formulaire("/save", "Ali", "triki@test.tn", "secret").param("user.username", "ali"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cet email est déjà utilisé")));
        mockMvc.perform(formulaire("/update", "Sami", "leila@test.tn", "").param("id", "" + sami.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cet email est déjà utilisé")));
    }

    @Test
    public void modifierSansMotDePasseGardeLancien() throws Exception {
        String ancien = userRepos.findById("sami").get().getPassword();

        mockMvc.perform(formulaire("/update", "Samir", "sami@test.tn", "").param("id", "" + sami.getId()))
                .andExpect(redirectedUrl("index"));
        relireDepuisMySQL();

        assertEquals("Samir", etudiantService.trouver(sami.getId()).getNom());
        assertEquals(ancien, userRepos.findById("sami").get().getPassword());
    }

    @Test
    public void leMotDePasseNestJamaisDansLaPage() throws Exception {
        String crypte = userRepos.findById("sami").get().getPassword();

        mockMvc.perform(get(BASE + "/edit?id=" + sami.getId()).session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sami@test.tn")))
                .andExpect(content().string(not(containsString(crypte))));
        mockMvc.perform(get(BASE + "/index").session(admin))
                .andExpect(content().string(not(containsString(crypte))));
    }

    // Fields added by hand to the request must be ignored
    @Test
    public void leFormulaireNePeutPasChangerLeRoleNiLeCompte() throws Exception {
        Long idLeila = stageLeila.getEtudiant().getId();
        mockMvc.perform(formulaire("/update", "Samir", "sami@test.tn", "")
                .param("id", "" + sami.getId())
                .param("etudiant.id", "" + idLeila)
                .param("user.username", "admin")
                .param("user.actived", "false")
                .param("user.password", "pirate")
                .param("user.roles", "ADMIN")
                .param("user.roles[0].role", "ADMIN"))
                .andExpect(redirectedUrl("index"));
        relireDepuisMySQL();

        Etudiant etudiant = etudiantService.trouver(sami.getId());
        User user = etudiant.getUser();
        assertEquals("sami", user.getUsername());
        assertTrue(user.isActived());
        assertTrue(passwordEncoder.matches("secret", user.getPassword()));
        assertEquals(1, user.getRoles().size());
        assertEquals("ETUDIANT", user.getRoles().iterator().next().getRole());
        assertEquals("leila", etudiantService.trouver(idLeila).getNom());
    }

    @Test
    public void ajouterAvecUnIdNeRemplacePersonne() throws Exception {
        mockMvc.perform(formulaire("/save", "Ali", "ali@test.tn", "secret")
                .param("user.username", "ali").param("id", "" + sami.getId()).param("user.actived", "false"))
                .andExpect(redirectedUrl("index"));
        relireDepuisMySQL();

        assertEquals("sami", etudiantService.trouver(sami.getId()).getNom());
        assertEquals(3, compter("Etudiant"));
        assertTrue(userRepos.findById("ali").get().isActived());
    }

    @Test
    public void unRefusDeSuppressionEstAfficheDansLaListe() throws Exception {
        String message = "Cet étudiant a un stage : suppression impossible";

        mockMvc.perform(supprimer(sami.getId()))
                .andExpect(redirectedUrl("index?page=0&motCle="))
                .andExpect(flash().attribute("erreur", message));
        mockMvc.perform(get(BASE + "/index").session(admin).flashAttr("erreur", message))
                .andExpect(content().string(containsString(message)));
        assertEquals(2, compter("Etudiant"));
    }

    @Test
    public void supprimerUnEtudiantSansStage() throws Exception {
        Long id = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();

        // A simple link (GET) must not delete anything
        mockMvc.perform(get(BASE + "/delete?id=" + id + "&page=0&motCle=").session(admin))
                .andExpect(status().isMethodNotAllowed());
        assertTrue(userRepos.existsById("nouveau"));

        mockMvc.perform(supprimer(id)).andExpect(flash().attribute("message", "Étudiant supprimé"));
        relireDepuisMySQL();
        assertFalse(userRepos.existsById("nouveau"));
    }

    @Test
    public void affecterUnEnseignant() throws Exception {
        Long idAutre = stageLeila.getEtudiant().getEnseignant().getId();

        mockMvc.perform(get(BASE + "/affectation?id=" + sami.getId()).session(admin))
                .andExpect(content().string(containsString("Prenom triki")))
                .andExpect(content().string(containsString("Prenom autre")));
        mockMvc.perform(post(BASE + "/affecter").session(admin)
                .param("id", "" + sami.getId()).param("enseignantId", "" + idAutre))
                .andExpect(redirectedUrl("index"));
        relireDepuisMySQL();

        assertEquals("autre", etudiantService.trouver(sami.getId()).getEnseignant().getNom());
    }

    @Test
    public void leHtmlTapeDansUnNomNestPasExecute() throws Exception {
        etudiantService.modifier(sami.getId(), new Etudiant("<script>x</script>", "P", "s@test.tn", null), "");
        relireDepuisMySQL();

        mockMvc.perform(get(BASE + "/index").session(admin))
                .andExpect(content().string(containsString("&lt;script&gt;")))
                .andExpect(content().string(not(containsString("<script>"))));
    }

    private MockHttpServletRequestBuilder formulaire(String action, String nom, String email, String motDePasse) {
        return post(BASE + action).session(admin)
                .param("nom", nom).param("prenom", "Prenom tape").param("email", email)
                .param("motDePasse", motDePasse);
    }

    private MockHttpServletRequestBuilder supprimer(Long id) {
        return post(BASE + "/delete").session(admin)
                .param("id", "" + id).param("page", "0").param("motCle", "");
    }
}
