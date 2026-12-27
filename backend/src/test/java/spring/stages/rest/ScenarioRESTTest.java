package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;

// The whole life of an internship, only with the API
public class ScenarioRESTTest extends RESTTest {

    @Test
    public void duCompteAuStageTermine() throws Exception {
        String admin = token("admin", motDePasseAdmin);
        Object prof = ajouter("/api/admin/enseignants", personne("prof"), admin);
        Object eleve = ajouter("/api/admin/etudiants", personne("eleve"), admin);
        Object societe = ajouter("/api/admin/entreprises", "{'nom':'Vermeg'}", admin);
        envoyer(PUT, "/api/admin/etudiants/" + eleve + "/enseignant", "{'enseignantId':" + prof + "}", admin)
                .andExpect(status().isOk());
        Object stage = ajouter("/api/admin/stages", "{'sujet':'Robotique','dateDebut':'2027-02-01',"
                + "'dateFin':'2027-06-30','etudiantId':" + eleve + ",'entrepriseId':" + societe + "}", admin);

        String etudiant = token("eleve", "secret");
        String enseignant = token("prof", "secret");
        ajouter("/api/etudiant/stage/livrables", "{'titre':'Rapport','lien':'https://test.tn/r.pdf'}", etudiant);
        ajouter("/api/enseignant/stages/" + stage + "/reunions", "{'date':'2027-03-01','sujet':'Point'}", enseignant);
        ajouter("/api/enseignant/stages/" + stage + "/observations", "{'contenu':'Bien'}", enseignant);

        List<Integer> etapes = lire(envoyer(GET, "/api/etudiant/stage/etapes", null, etudiant), "$[*].id");
        assertEquals(4, etapes.size());
        for (Integer id : etapes) {
            verifierTermine(stage, false, admin);
            envoyer(PUT, "/api/etudiant/etapes/" + id, "{'pourcentage':100}", etudiant).andExpect(status().isOk());
            envoyer(PUT, "/api/enseignant/etapes/" + id + "/validation", null, enseignant).andExpect(status().isOk());
        }

        verifierTermine(stage, true, admin);
        envoyer(GET, "/api/etudiant/stage", null, etudiant).andExpect(jsonPath("$.termine").value(true));
        envoyer(GET, "/api/admin/statistiques", null, admin).andExpect(jsonPath("$.termines").value(1));
    }

    private void verifierTermine(Object stage, boolean termine, String admin) throws Exception {
        envoyer(GET, "/api/admin/stages/" + stage, null, admin).andExpect(jsonPath("$.termine").value(termine));
    }

    private Object ajouter(String url, String corps, String token) throws Exception {
        return lire(envoyer(POST, url, corps, token).andExpect(status().isCreated()), "$.id");
    }

    private String personne(String nom) {
        return "{'nom':'" + nom + "','prenom':'P','email':'" + nom + "@test.tn','username':'" + nom
                + "','password':'secret'}";
    }
}
