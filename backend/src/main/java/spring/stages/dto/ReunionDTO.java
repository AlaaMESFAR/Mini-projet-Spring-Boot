package spring.stages.dto;

import java.sql.Date;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import spring.stages.model.Reunion;

public class ReunionDTO {

    // Read only: an id sent in the JSON is ignored, the real one is in the URL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotNull
    private LocalDate date;

    @NotBlank
    @Size(max = 200)
    private String sujet;

    @Size(max = 1000)
    private String compteRendu;

    // Entity -> JSON
    public static ReunionDTO depuis(Reunion reunion) {
        ReunionDTO dto = new ReunionDTO();
        dto.id = reunion.getId();
        dto.date = new Date(reunion.getDate().getTime()).toLocalDate();
        dto.sujet = reunion.getSujet();
        dto.compteRendu = reunion.getCompteRendu();
        return dto;
    }

    // JSON -> new entity. The service finds the stage with the id in the URL.
    public Reunion versEntite() {
        return new Reunion(Date.valueOf(date), sujet, compteRendu, null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public void setCompteRendu(String compteRendu) {
        this.compteRendu = compteRendu;
    }
}
