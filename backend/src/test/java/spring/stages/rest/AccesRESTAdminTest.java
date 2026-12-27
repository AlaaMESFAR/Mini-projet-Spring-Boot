package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import spring.stages.model.Etudiant;

// Every endpoint of /api/admin: 401 without a token, 403 for a teacher and a student
public class AccesRESTAdminTest extends RESTTest {

    private static final String PERSONNE =
            "{'nom':'A','prenom':'B','email':'a@test.tn','username':'a','password':'secret'}";

    @Test
    public void chaqueAdresseEstReserveeAladmin() throws Exception {
        String stage = "{'sujet':'R','dateDebut':'2027-02-01','dateFin':'2027-06-30','etudiantId':1,'entrepriseId':1}";
        String[] refuses = { null, token("triki", "secret"), token("sami", "secret") };
        for (String token : refuses) {
            verifierRessource("/api/admin/etudiants", PERSONNE, token);
            verifierRessource("/api/admin/enseignants", PERSONNE, token);
            verifierRessource("/api/admin/entreprises", "{'nom':'A'}", token);
            verifierRessource("/api/admin/stages", stage, token);
            verifierRefus(GET, "/api/admin/etudiants/sans-stage", null, token);
            verifierRefus(GET, "/api/admin/enseignants/tous", null, token);
            verifierRefus(GET, "/api/admin/entreprises/tous", null, token);
            verifierRefus(PUT, "/api/admin/etudiants/" + sami.getId() + "/enseignant", "{'enseignantId':1}", token);
            verifierRefus(GET, "/api/admin/statistiques", null, token);
        }
        assertEquals(2, compter("Etudiant"));
        assertEquals(2, compter("Stage"));
    }

    // The role is checked before the data
    @Test
    public void unMauvaisRoleDonne403MemeAvecDesDonneesInvalides() throws Exception {
        for (String token : new String[] { token("triki", "secret"), token("sami", "secret") }) {
            for (String corps : new String[] { "{}", "pas du json" }) {
                verifierRefus(POST, "/api/admin/etudiants", corps, token);
                verifierRefus(PUT, "/api/admin/stages/abc", corps, token);
            }
            verifierRefus(GET, "/api/admin/nimporte", null, token);
        }
    }

    private void verifierRessource(String base, String corps, String token) throws Exception {
        verifierRefus(GET, base, null, token);
        verifierRefus(POST, base, corps, token);
        verifierRefus(GET, base + "/1", null, token);
        verifierRefus(PUT, base + "/1", corps, token);
        verifierRefus(DELETE, base + "/1", null, token);
    }

    private void verifierRefus(HttpMethod methode, String url, String corps, String token) throws Exception {
        verifierErreur(envoyer(methode, url, corps, token), token == null ? 401 : 403, 0);
    }
}
