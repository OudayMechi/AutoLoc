package tn.esprit.autoloc.autolocapi.web.dto;

import tn.esprit.autoloc.autolocapi.domain.RoleEmploye;

public record EmployeDto(Long idEmploye, String nom, String prenom, RoleEmploye role, AgenceDto agence) {
}
