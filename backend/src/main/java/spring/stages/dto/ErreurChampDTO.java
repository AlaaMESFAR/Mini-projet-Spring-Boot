package spring.stages.dto;

public class ErreurChampDTO {

    private final String champ;
    private final String message;

    public ErreurChampDTO(String champ, String message) {
        this.champ = champ;
        this.message = message;
    }

    public String getChamp() {
        return champ;
    }

    public String getMessage() {
        return message;
    }
}
