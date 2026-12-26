package spring.stages.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import spring.stages.model.Entreprise;

public class EntrepriseDTO {

    // Read only: an id sent in the JSON is ignored, the real one is in the URL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    private String nom;

    @Size(max = 200)
    private String adresse;

    @Email
    @Size(max = 100)
    private String email;

    @Size(max = 20)
    private String telephone;

    // Entity -> JSON
    public static EntrepriseDTO depuis(Entreprise entreprise) {
        EntrepriseDTO dto = new EntrepriseDTO();
        dto.id = entreprise.getId();
        dto.nom = entreprise.getNom();
        dto.adresse = entreprise.getAdresse();
        dto.email = entreprise.getEmail();
        dto.telephone = entreprise.getTelephone();
        return dto;
    }

    // JSON -> new entity
    public Entreprise versEntite() {
        return new Entreprise(nom, adresse, email, telephone);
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

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
