package spring.stages.dto;

import java.sql.Date;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import spring.stages.model.Livrable;

public class LivrableDTO {

    // Read only: an id sent in the JSON is ignored, the real one is in the URL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    private String titre;

    @Size(max = 500)
    private String description;

    // Only web links: a "javascript:" link would run code when clicked
    @Pattern(regexp = "(https?://.*)?", message = "doit commencer par http:// ou https://")
    @Size(max = 500)
    private String lien;

    // Read only: the service writes the date of the day
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDate dateDepot;

    // Entity -> JSON
    public static LivrableDTO depuis(Livrable livrable) {
        LivrableDTO dto = new LivrableDTO();
        dto.id = livrable.getId();
        dto.titre = livrable.getTitre();
        dto.description = livrable.getDescription();
        dto.lien = livrable.getLien();
        dto.dateDepot = new Date(livrable.getDateDepot().getTime()).toLocalDate();
        return dto;
    }

    // JSON -> new entity. The service adds the date and the stage of the student.
    public Livrable versEntite() {
        return new Livrable(titre, description, lien, null, null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public LocalDate getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(LocalDate dateDepot) {
        this.dateDepot = dateDepot;
    }
}
