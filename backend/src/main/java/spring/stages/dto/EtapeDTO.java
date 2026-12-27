package spring.stages.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import spring.stages.model.Etape;

public class EtapeDTO {

    // Read only: an id sent in the JSON is ignored, the real one is in the URL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String libelle;

    // Integer and not int: a missing value is refused instead of becoming 0
    @NotNull
    @Min(0)
    @Max(100)
    private Integer pourcentage;

    @Size(max = 500)
    private String commentaire;

    // Read only: only the teacher validates, with another URL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean validee;

    // Entity -> JSON
    public static EtapeDTO depuis(Etape etape) {
        EtapeDTO dto = new EtapeDTO();
        dto.id = etape.getId();
        dto.libelle = etape.getLibelle();
        dto.pourcentage = etape.getPourcentage();
        dto.commentaire = etape.getCommentaire();
        dto.validee = etape.isValidee();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public Integer getPourcentage() {
        return pourcentage;
    }

    public void setPourcentage(Integer pourcentage) {
        this.pourcentage = pourcentage;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public boolean isValidee() {
        return validee;
    }

    public void setValidee(boolean validee) {
        this.validee = validee;
    }
}
