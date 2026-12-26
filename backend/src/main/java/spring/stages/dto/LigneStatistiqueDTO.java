package spring.stages.dto;

public class LigneStatistiqueDTO {

    private final String nom;
    private final long nombre;

    public LigneStatistiqueDTO(String nom, long nombre) {
        this.nom = nom;
        this.nombre = nombre;
    }

    public String getNom() {
        return nom;
    }

    public long getNombre() {
        return nombre;
    }
}
