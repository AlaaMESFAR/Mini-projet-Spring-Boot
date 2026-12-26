package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.RequestDispatcher;

@ExtendWith(OutputCaptureExtension.class)
public class ErreurTest extends ControllerTest {

    @Autowired
    private ErreurAdvice erreurAdvice;

    @Test
    public void unParametreIncorrectOuManquantMontreLaPage400() throws Exception {
        MockHttpSession admin = sessionAdmin();
        for (String url : new String[] { "/admin/etudiants/index?page=abc", "/admin/stages/index?page=99999999999",
                "/admin/enseignants/edit", "/admin/entreprises/edit?id=abc", "/admin/etudiants/edit?id=" }) {
            verifierPage(get(url).session(admin), 400, "Demande incorrecte");
        }
        verifierPage(post("/admin/etudiants/delete").session(admin), 400, "Demande incorrecte");
        verifierPage(get("/enseignant/stages/detail?id=abc").session(session("triki", "secret")), 400,
                "Demande incorrecte");
    }

    @Test
    public void unMauvaisRoleMontreLaPage403() throws Exception {
        verifierPage(get("/admin/etudiants/index").session(session("sami", "secret")), 403, "Accès interdit");
        verifierPage(get("/etudiant/stage").session(session("triki", "secret")), 403, "Accès interdit");
        verifierPage(post("/admin/etudiants/delete?id=1&page=0&motCle=").session(session("sami", "secret")), 403,
                "Accès interdit");
    }

    @Test
    public void lesDonneesDunAutreMontrentLaPage403() throws Exception {
        Long idEtape = etapeService.listerPourEtudiant("leila").get(0).getId();

        verifierPage(get("/enseignant/stages/detail?id=" + stageLeila.getId()).session(session("triki", "secret")),
                403, "Accès interdit");
        verifierPage(get("/etudiant/etapes/edit?id=" + idEtape).session(session("sami", "secret")), 403,
                "Accès interdit");
    }

    @Test
    public void unObjetInexistantMontreLaPage404() throws Exception {
        verifierPage(get("/admin/etudiants/edit?id=999999").session(sessionAdmin()), 404, "Page introuvable");
        verifierPage(get("/enseignant/stages/detail?id=999999").session(session("triki", "secret")), 404,
                "Page introuvable");
    }

    @Test
    public void laPageDerreurGardeLeMenuDuRole() throws Exception {
        mockMvc.perform(get("/admin/etudiants/index").session(session("sami", "secret")))
                .andExpect(content().string(containsString("Mon stage")))
                .andExpect(content().string(not(containsString("Statistiques"))));
    }

    // The details of a real problem are in the server log, never in the page
    @Test
    public void uneErreurInterneEstDansLeJournalSeulement(CapturedOutput journal) throws Exception {
        MockMvc panne = MockMvcBuilders.standaloneSetup(new ControleurEnPanne())
                .setControllerAdvice(erreurAdvice).build();

        panne.perform(get("/panne"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"))
                .andExpect(model().size(1))
                .andExpect(model().attributeExists("role"));

        assertTrue(journal.getOut().contains("Erreur interne sur /panne"));
        assertTrue(journal.getOut().contains("mot de passe MySQL faux"));
    }

    // Errors outside our controllers (unknown URL, GET instead of POST): Spring Boot opens /error
    @Test
    public void lesAutresErreursUtilisentLesMemesPages() throws Exception {
        verifierPage(erreurSpringBoot(404).accept(MediaType.TEXT_HTML), 404, "Page introuvable");
        mockMvc.perform(erreurSpringBoot(404).accept(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("Statistiques")));
        verifierPage(erreurSpringBoot(405).accept(MediaType.TEXT_HTML), 405, "Action impossible");
        verifierPage(erreurSpringBoot(500).accept(MediaType.TEXT_HTML), 500, "Erreur interne");
        mockMvc.perform(erreurSpringBoot(404).accept(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    private MockHttpServletRequestBuilder erreurSpringBoot(int code) throws Exception {
        return get("/error").session(sessionAdmin()).requestAttr(RequestDispatcher.ERROR_STATUS_CODE, code)
                .requestAttr(RequestDispatcher.ERROR_EXCEPTION, new IllegalStateException("java.lang.Secret"));
    }

    private void verifierPage(MockHttpServletRequestBuilder requete, int code, String titre) throws Exception {
        mockMvc.perform(requete)
                .andExpect(status().is(code))
                .andExpect(content().string(containsString(titre)))
                .andExpect(content().string(containsString("Retour à l'accueil")))
                .andExpect(content().string(not(containsString("alert-success"))))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("java."))));
    }

    // A page controller with a bug, used only by this test
    @Controller
    static class ControleurEnPanne {

        @GetMapping("/panne")
        public String panne() {
            throw new IllegalStateException("mot de passe MySQL faux");
        }
    }
}
