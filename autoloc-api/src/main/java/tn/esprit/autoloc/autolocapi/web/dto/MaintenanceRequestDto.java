package tn.esprit.autoloc.autolocapi.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRequestDto(
    @NotNull LocalDate dateDebut,
    LocalDate dateFin,
    @Size(max = 255) String description,
    @DecimalMin("0.0") BigDecimal cout,
    @Valid VehiculeReferenceDto vehicule) {
}
