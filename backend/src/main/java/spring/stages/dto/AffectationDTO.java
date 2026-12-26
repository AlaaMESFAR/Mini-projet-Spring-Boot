package spring.stages.dto;

import jakarta.validation.constraints.NotNull;

public class AffectationDTO {

    @NotNull
    private Long enseignantId;

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }
}
