package spring.stages.dto;

import java.sql.Date;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import spring.stages.model.Observation;

public class ObservationDTO {

    // Read only: an id sent in the JSON is ignored, the real one is in the URL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    // Read only: the service writes the date of the day
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDate date;

    @NotBlank
    @Size(max = 1000)
    private String contenu;

    @Size(max = 1000)
    private String recommandation;

    // Entity -> JSON
    public static ObservationDTO depuis(Observation observation) {
        ObservationDTO dto = new ObservationDTO();
        dto.id = observation.getId();
        dto.date = new Date(observation.getDate().getTime()).toLocalDate();
        dto.contenu = observation.getContenu();
        dto.recommandation = observation.getRecommandation();
        return dto;
    }

    // JSON -> new entity. The service adds the date and the stage.
    public Observation versEntite() {
        return new Observation(null, contenu, recommandation, null);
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

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getRecommandation() {
        return recommandation;
    }

    public void setRecommandation(String recommandation) {
        this.recommandation = recommandation;
    }
}
