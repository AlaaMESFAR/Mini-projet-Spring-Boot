package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import spring.stages.model.Etudiant;
import spring.stages.model.User;
import spring.stages.repository.UserRepository;

public class EtudiantRESTControllerTest extends RESTTest {

    private static final String BASE = "/api/admin/etudiants";
    private static final String ALI =
            "{'nom':'Ali','prenom':'Ben','email':'ali@test.tn','username':'ali','password':'secret'}";

    @Autowired
    private UserRepository userRepos;

    private String admin;

    @BeforeEach
    public void ouvrirLeToken() throws Exception {
        admin = token("admin", motDePasseAdmin);
    }

    @Test
    public void listerAvecPaginationEtRecherche() throws Exception {
        for (int i = 1; i <= 5; i++) {
            creerEtudiant("etudiant" + i, triki);
        }
        relireDepuisMySQL();

        appeler(GET, "", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(6))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.length()").value(3));
        appeler(GET, "?page=1", null).andExpect(jsonPath("$.content[0].nom").value("sami"));
        appeler(GET, "?page=99", null).andExpect(jsonPath("$.page").value(1));
        appeler(GET, "?motCle=lei", null).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].username").value("leila"));
        verifierErreur(appeler(GET, "?page=abc", null), 400, 0);
    }

    @Test
    public void trouver() throws Exception {
        appeler(GET, "/" + sami.getId(), null).andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("sami"))
                .andExpect(jsonPath("$.enseignantId").value(triki.getId()))
                .andExpect(jsonPath("$.enseignantNom").value("Prenom triki"))
                .andExpect(jsonPath("$.stageId").value(stageSami.getId()));
        verifierErreur(appeler(GET, "/999999", null), 404, 0);
        verifierErreur(appeler(GET, "/abc", null), 400, 0);
    }

    @Test
    public void ajouter() throws Exception {
        appeler(POST, "", ALI).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value("ali"));
        token("ali", "secret");
    }

    @Test
    public void lesDonneesInvalidesDonnentLaListeDesChamps() throws Exception {
        verifierErreur(appeler(POST, "", "{'nom':'','prenom':'B','email':'pas-un-email'}"), 400, 2);
        verifierErreur(appeler(PUT, "/" + sami.getId(), "{'nom':'A','prenom':'','email':'a@test.tn'}"), 400, 1);
        appeler(PUT, "/" + sami.getId(), "{'nom':'A','prenom':'','email':'a@test.tn'}")
                .andExpect(jsonPath("$.erreurs[0].champ").value("prenom"))
                .andExpect(jsonPath("$.erreurs[0].message").value("ne doit pas être vide"));
        for (String corps : new String[] { "pas du json", "{'nom':", "null", "[]" }) {
            verifierErreur(appeler(POST, "", corps), 400, 0);
        }
        assertEquals(2, compter("Etudiant"));
    }

    @Test
    public void lesReglesDuServiceDonnent400() throws Exception {
        verifierErreur(appeler(POST, "", ALI.replace("'ali'", "'sami'")), 400, 0);
        verifierErreur(appeler(POST, "", ALI.replace("ali@test.tn", "triki@test.tn")), 400, 0);
        verifierErreur(appeler(POST, "", ALI.replace("'secret'", "''")), 400, 0);
        verifierErreur(appeler(POST, "", ALI.replace("'secret'", "'" + "x".repeat(73) + "'")), 400, 0);
        appeler(DELETE, "/" + sami.getId(), null).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cet étudiant a un stage : suppression impossible"));
        assertEquals(2, compter("Etudiant"));
    }

    @Test
    public void modifierEtGarderLeMotDePasseVide() throws Exception {
        String corps = "{'nom':'Nouveau','prenom':'P','email':'n@test.tn','username':'autre-nom'%s}";
        appeler(PUT, "/" + sami.getId(), corps.formatted("")).andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Nouveau"))
                .andExpect(jsonPath("$.username").value("sami"));
        appeler(PUT, "/" + sami.getId(), corps.formatted(",'password':''")).andExpect(status().isOk());
        token("sami", "secret");

        appeler(PUT, "/" + sami.getId(), corps.formatted(",'password':'change'")).andExpect(status().isOk());
        token("sami", "change");
        verifierErreur(appeler(PUT, "/999999", corps.formatted("")), 404, 0);
    }

    @Test
    public void lesChampsInterditsSontIgnores() throws Exception {
        String pirate = ALI.replace("}", ",'id':" + sami.getId() + ",'role':'ADMIN','roles':[{'role':'ADMIN'}],"
                + "'actived':false,'user':{'username':'admin'},'stageId':" + stageSami.getId()
                + ",'enseignantId':" + triki.getId() + "}");
        ResultActions ajout = appeler(POST, "", pirate).andExpect(status().isCreated())
                .andExpect(jsonPath("$.enseignantId").isEmpty()).andExpect(jsonPath("$.stageId").isEmpty());
        assertTrue(!lire(ajout, "$.id").equals(sami.getId().intValue()));
        verifierCompte("ali");

        appeler(PUT, "/" + sami.getId(), pirate.replace("ali@test.tn", "s@test.tn")
                .replace("'id':" + sami.getId(), "'id':" + stageLeila.getEtudiant().getId()))
                .andExpect(jsonPath("$.id").value(sami.getId()));
        verifierCompte("sami");
        assertEquals("leila", etudiantService.trouver(stageLeila.getEtudiant().getId()).getNom());
    }

    @Test
    public void supprimer() throws Exception {
        Long id = creerEtudiant("nouveau", triki).getId();
        relireDepuisMySQL();

        appeler(DELETE, "/" + id, null).andExpect(status().isNoContent()).andExpect(content().string(""));
        verifierErreur(appeler(GET, "/" + id, null), 404, 0);
        verifierErreur(appeler(DELETE, "/" + id, null), 404, 0);
    }

    @Test
    public void affecterUnEnseignant() throws Exception {
        Long idAutre = stageLeila.getEtudiant().getEnseignant().getId();
        String url = "/" + sami.getId() + "/enseignant";

        appeler(PUT, url, "{'enseignantId':" + idAutre + "}").andExpect(status().isOk())
                .andExpect(jsonPath("$.enseignantNom").value("Prenom autre"));
        verifierErreur(appeler(PUT, url, "{}"), 400, 1);
        verifierErreur(appeler(PUT, url, "{'enseignantId':999999}"), 404, 0);
        verifierErreur(appeler(PUT, "/999999/enseignant", "{'enseignantId':" + idAutre + "}"), 404, 0);
    }

    @Test
    public void listerLesEtudiantsSansStage() throws Exception {
        creerEtudiant("nouveau", triki);
        relireDepuisMySQL();

        appeler(GET, "/sans-stage", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("nouveau"));
    }

    private void verifierCompte(String username) {
        User user = userRepos.findById(username).get();
        assertTrue(user.isActived());
        assertEquals(1, user.getRoles().size());
        assertEquals("ETUDIANT", user.getRoles().iterator().next().getRole());
    }

    private ResultActions appeler(HttpMethod methode, String url, String corps) throws Exception {
        return envoyer(methode, BASE + url, corps, admin);
    }
}
