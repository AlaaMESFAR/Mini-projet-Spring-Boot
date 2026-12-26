package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Stage {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank
    @Size(max = 200)
    private String sujet;

    @NotNull
    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dateDebut;

    @NotNull
    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dateFin;

    @OneToOne(optional = false)
    private Etudiant etudiant;

    @ManyToOne(optional = false)
    private Entreprise entreprise;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL)
    @OrderBy("id")
    private Collection<Etape> etapes = new ArrayList<Etape>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL)
    @OrderBy("id")
    private Collection<Reunion> reunions = new ArrayList<Reunion>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL)
    @OrderBy("id")
    private Collection<Observation> observations = new ArrayList<Observation>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL)
    @OrderBy("id")
    private Collection<Livrable> livrables = new ArrayList<Livrable>();

    public Stage() {
    }

    public Stage(String sujet, Date dateDebut, Date dateFin, Etudiant etudiant, Entreprise entreprise) {
        this.sujet = sujet;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.etudiant = etudiant;
        this.entreprise = entreprise;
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

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Date getDateFin() {
        return dateFin;
    }

    public void setDateFin(Date dateFin) {
        this.dateFin = dateFin;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public Collection<Etape> getEtapes() {
        return etapes;
    }

    public void setEtapes(Collection<Etape> etapes) {
        this.etapes = etapes;
    }

    public Collection<Reunion> getReunions() {
        return reunions;
    }

    public void setReunions(Collection<Reunion> reunions) {
        this.reunions = reunions;
    }

    public Collection<Observation> getObservations() {
        return observations;
    }

    public void setObservations(Collection<Observation> observations) {
        this.observations = observations;
    }

    public Collection<Livrable> getLivrables() {
        return livrables;
    }

    public void setLivrables(Collection<Livrable> livrables) {
        this.livrables = livrables;
    }

    // Finished = all its steps are validated
    public boolean isTermine() {
        for (Etape etape : etapes) {
            if (!etape.isValidee()) {
                return false;
            }
        }
        return !etapes.isEmpty();
    }
}
