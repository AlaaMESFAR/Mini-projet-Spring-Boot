package spring.stages.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import spring.stages.model.Enseignant;

public class EnseignantDTO {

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

    // Entity -> JSON
    public static EnseignantDTO depuis(Enseignant enseignant) {
        EnseignantDTO dto = new EnseignantDTO();
        dto.id = enseignant.getId();
        dto.nom = enseignant.getNom();
        dto.prenom = enseignant.getPrenom();
        dto.email = enseignant.getEmail();
        dto.username = enseignant.getUser().getUsername();
        return dto;
    }

    // JSON -> new entity. The account and the role are created by the service.
    public Enseignant versEntite() {
        return new Enseignant(nom, prenom, email, null);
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
}
