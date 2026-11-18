package tn.esprit.autoloc.autolocapi.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.autolocapi.domain.RoleEmploye;

public record EmployeRequestDto(
    @NotBlank @Size(max = 50) String nom,
    @NotBlank @Size(max = 50) String prenom,
    @NotNull RoleEmploye role,
    @Valid AgenceReferenceDto agence) {
}
