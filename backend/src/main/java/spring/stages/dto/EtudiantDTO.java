package spring.stages.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import spring.stages.model.Etudiant;

public class EtudiantDTO {

    // Read only: an id sent in the JSON is ignored, the real one is in the URL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    private String nom;

    @NotBlank
    @Size(max = 50)
    private String prenom;

    @NotBlank
    @Email
    @Size(max = 100)
    private String email;

    // Used only when adding: the service checks it, and never changes it afterwards
    @Size(max = 50)
    private String username;

    // Write only: accepted in a request, never put in an answer
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    // Read only: PUT /etudiants/{id}/enseignant assigns the teacher
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long enseignantId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String enseignantNom;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long stageId;

    // Entity -> JSON
    public static EtudiantDTO depuis(Etudiant etudiant) {
        EtudiantDTO dto = new EtudiantDTO();
        dto.id = etudiant.getId();
        dto.nom = etudiant.getNom();
        dto.prenom = etudiant.getPrenom();
        dto.email = etudiant.getEmail();
        dto.username = etudiant.getUser().getUsername();
        if (etudiant.getEnseignant() != null) {
            dto.enseignantId = etudiant.getEnseignant().getId();
            dto.enseignantNom = etudiant.getEnseignant().getPrenom() + " " + etudiant.getEnseignant().getNom();
        }
        if (etudiant.getStage() != null) {
            dto.stageId = etudiant.getStage().getId();
        }
        return dto;
    }

    // JSON -> new entity. The account and the role are created by the service.
    public Etudiant versEntite() {
        return new Etudiant(nom, prenom, email, null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }

    public String getEnseignantNom() {
        return enseignantNom;
    }

    public void setEnseignantNom(String enseignantNom) {
        this.enseignantNom = enseignantNom;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }
}
