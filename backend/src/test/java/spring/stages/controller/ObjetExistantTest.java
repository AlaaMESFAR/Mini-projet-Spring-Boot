package spring.stages.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import spring.stages.model.Entreprise;

// Attack: "etudiant=5" has the name of the model attribute, so Spring could load student 5
// and write the form into it. The object with this id must never change.
public class ObjetExistantTest extends ControllerTest {

    private MockHttpSession admin;

    @BeforeEach
    public void ouvrirLaSession() throws Exception {
        admin = sessionAdmin();
    }

    @Test
    public void ajouterUnEtudiant() throws Exception {
        envoyer(personne("/admin/etudiants/save").param("etudiant", "" + sami.getId()));
        assertEquals("sami", etudiantService.trouver(sami.getId()).getNom());
    }

    @Test
    public void modifierUnEtudiant() throws Exception {
        Long idAutre = stageLeila.getEtudiant().getId();
        envoyer(personne("/admin/etudiants/update").param("id", "" + idAutre).param("etudiant", "" + sami.getId()));
        assertEquals("sami", etudiantService.trouver(sami.getId()).getNom());
        assertEquals("Pirate", etudiantService.trouver(idAutre).getNom());
    }

    @Test
    public void ajouterUnEnseignant() throws Exception {
        envoyer(personne("/admin/enseignants/save").param("enseignant", "" + triki.getId()));
        assertEquals("triki", enseignantService.trouver(triki.getId()).getNom());
    }

    @Test
    public void modifierUnEnseignant() throws Exception {
        Long idAutre = stageLeila.getEtudiant().getEnseignant().getId();
        envoyer(personne("/admin/enseignants/update").param("id", "" + idAutre)
                .param("enseignant", "" + triki.getId()));
        assertEquals("triki", enseignantService.trouver(triki.getId()).getNom());
        assertEquals("Pirate", enseignantService.trouver(idAutre).getNom());
    }

    @Test
    public void ajouterUneEntreprise() throws Exception {
        envoyer(post("/admin/entreprises/save").param("nom", "Pirate")
                .param("entreprise", "" + entreprise.getId()));
        assertEquals("Sofrecom", entrepriseService.trouver(entreprise.getId()).getNom());
    }

    @Test
    public void modifierUneEntreprise() throws Exception {
        Long idAutre = entrepriseService.ajouter(new Entreprise("Vermeg", "", "", "")).getId();
        relireDepuisMySQL();
        envoyer(post("/admin/entreprises/update").param("nom", "Pirate").param("id", "" + idAutre)
                .param("entreprise", "" + entreprise.getId()));
        assertEquals("Sofrecom", entrepriseService.trouver(entreprise.getId()).getNom());
        assertEquals("Pirate", entrepriseService.trouver(idAutre).getNom());
    }

    @Test
    public void ajouterUnStage() throws Exception {
        Long idNouveau = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();
        envoyer(stage("/admin/stages/save").param("etudiantId", "" + idNouveau)
                .param("stage", "" + stageSami.getId()));
        assertEquals("Application web", stageService.trouver(stageSami.getId()).getSujet());
    }

    @Test
    public void modifierUnStage() throws Exception {
        envoyer(stage("/admin/stages/update").param("id", "" + stageLeila.getId())
                .param("stage", "" + stageSami.getId()));
        assertEquals("Application web", stageService.trouver(stageSami.getId()).getSujet());
        assertEquals("Pirate", stageService.trouver(stageLeila.getId()).getSujet());
    }

    private MockHttpServletRequestBuilder personne(String url) {
        return post(url).param("nom", "Pirate").param("prenom", "P").param("email", "pirate@test.tn")
                .param("user.username", "pirate").param("motDePasse", "secret");
    }

    private MockHttpServletRequestBuilder stage(String url) {
        return post(url).param("sujet", "Pirate").param("dateDebut", "2027-02-01").param("dateFin", "2027-06-30")
                .param("entrepriseId", "" + entreprise.getId());
    }

    private void envoyer(MockHttpServletRequestBuilder requete) throws Exception {
        mockMvc.perform(requete.session(admin)).andExpect(redirectedUrl("index"));
        relireDepuisMySQL();
    }
}
