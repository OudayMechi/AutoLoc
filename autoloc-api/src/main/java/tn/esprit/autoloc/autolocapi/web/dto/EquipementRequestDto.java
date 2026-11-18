package tn.esprit.autoloc.autolocapi.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record EquipementRequestDto(
    @NotBlank @Size(max = 100) String libelle,
    @PositiveOrZero Integer quantite) {
}
