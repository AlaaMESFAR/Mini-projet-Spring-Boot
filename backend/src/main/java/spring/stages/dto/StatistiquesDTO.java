package spring.stages.dto;

import java.util.List;

public class StatistiquesDTO {

    private final long total;
    private final long enCours;
    private final long termines;
    private final List<LigneStatistiqueDTO> parEntreprise;
    private final List<LigneStatistiqueDTO> parEnseignant;

    public StatistiquesDTO(long total, long enCours, long termines, List<LigneStatistiqueDTO> parEntreprise, List<LigneStatistiqueDTO> parEnseignant) {
        this.total = total;
        this.enCours = enCours;
        this.termines = termines;
        this.parEntreprise = parEntreprise;
        this.parEnseignant = parEnseignant;
    }

    public long getTotal() {
        return total;
    }

    public long getEnCours() {
        return enCours;
    }

    public long getTermines() {
        return termines;
    }

    public List<LigneStatistiqueDTO> getParEntreprise() {
        return parEntreprise;
    }

    public List<LigneStatistiqueDTO> getParEnseignant() {
        return parEnseignant;
    }
}
