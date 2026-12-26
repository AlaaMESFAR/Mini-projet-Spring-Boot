package spring.stages.dto;

import java.sql.Date;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;

public class StageDTO {

    // Read only: an id sent in the JSON is ignored, the real one is in the URL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    private String sujet;

    // LocalDate is a day without time: no time zone can move it to the day before
    @NotNull
    private LocalDate dateDebut;

    @NotNull
    private LocalDate dateFin;

    // Used only when adding: the student of a stage never changes
    private Long etudiantId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String etudiantNom;

    private Long entrepriseId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String entrepriseNom;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String enseignantNom;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean termine;

    // Entity -> JSON
    public static StageDTO depuis(Stage stage) {
        Etudiant etudiant = stage.getEtudiant();
        StageDTO dto = new StageDTO();
        dto.id = stage.getId();
        dto.sujet = stage.getSujet();
        dto.dateDebut = new Date(stage.getDateDebut().getTime()).toLocalDate();
        dto.dateFin = new Date(stage.getDateFin().getTime()).toLocalDate();
        dto.etudiantId = etudiant.getId();
        dto.etudiantNom = etudiant.getPrenom() + " " + etudiant.getNom();
        dto.entrepriseId = stage.getEntreprise().getId();
        dto.entrepriseNom = stage.getEntreprise().getNom();
        if (etudiant.getEnseignant() != null) {
            dto.enseignantNom = etudiant.getEnseignant().getPrenom() + " " + etudiant.getEnseignant().getNom();
        }
        dto.termine = stage.isTermine();
        return dto;
    }

    // JSON -> new entity. The service finds the student and the company with their ids.
    public Stage versEntite() {
        return new Stage(sujet, Date.valueOf(dateDebut), Date.valueOf(dateFin), null, null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public String getEtudiantNom() {
        return etudiantNom;
    }

    public void setEtudiantNom(String etudiantNom) {
        this.etudiantNom = etudiantNom;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }

    public String getEntrepriseNom() {
        return entrepriseNom;
    }

    public void setEntrepriseNom(String entrepriseNom) {
        this.entrepriseNom = entrepriseNom;
    }

    public String getEnseignantNom() {
        return enseignantNom;
    }

    public void setEnseignantNom(String enseignantNom) {
        this.enseignantNom = enseignantNom;
    }

    public boolean isTermine() {
        return termine;
    }

    public void setTermine(boolean termine) {
        this.termine = termine;
    }
}
