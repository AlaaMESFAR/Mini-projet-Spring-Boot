package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

// The only JSON format of our errors. "erreurs" is empty when no field is concerned.
public class ErreurDTO {

    private final int status;
    private final String message;
    private final List<ErreurChampDTO> erreurs;

    public ErreurDTO(int status, String message, List<ErreurChampDTO> erreurs) {
        this.status = status;
        this.message = message;
        this.erreurs = erreurs;
    }

    public ErreurDTO(int status, String message) {
        this(status, message, new ArrayList<>());
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<ErreurChampDTO> getErreurs() {
        return erreurs;
    }
}
