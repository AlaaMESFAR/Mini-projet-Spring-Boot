package spring.stages.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class Livrable {

    @Id
    @GeneratedValue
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

    // Set by the service, so it is not a form field
    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    private Date dateDepot;

    @ManyToOne(optional = false)
    private Stage stage;

    public Livrable() {
    }

    public Livrable(String titre, String description, String lien, Date dateDepot, Stage stage) {
        this.titre = titre;
        this.description = description;
        this.lien = lien;
        this.dateDepot = dateDepot;
        this.stage = stage;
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

    public Date getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(Date dateDepot) {
        this.dateDepot = dateDepot;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
}
