package tn.esprit.autoloc.autolocapi.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;

public record ReservationRequestDto(
    @NotNull LocalDate dateDebut,
    @NotNull LocalDate dateFin,
    @NotNull StatutReservation statut,
    @Valid VehiculeReferenceDto vehicule,
    @Valid ClientReferenceDto client) {
}
