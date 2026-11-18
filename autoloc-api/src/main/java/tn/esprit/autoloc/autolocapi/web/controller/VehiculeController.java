package tn.esprit.autoloc.autolocapi.web.controller;

import java.util.List;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.autolocapi.service.IVehiculeService;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeDTO;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeRequestDto;
import tn.esprit.autoloc.autolocapi.web.mapper.ApiMapper;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Gestion des véhicules")
public class VehiculeController {

  private final IVehiculeService vehiculeService;
  private final ApiMapper mapper;

  @GetMapping
  @Operation(summary = "Lister les véhicules")
  @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée")
  public List<VehiculeDTO> getAllVehicules() {
    return vehiculeService.findAll().stream().map(mapper::toDto).toList();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Consulter un véhicule")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Véhicule récupéré"),
      @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
  })
  public VehiculeDTO getVehiculeById(
      @Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long id) {
    return mapper.toDto(vehiculeService.findById(id));
  }

  @PostMapping
  @Operation(summary = "Créer un véhicule")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Véhicule créé"),
      @ApiResponse(responseCode = "400", description = "Données invalides")
  })
  public ResponseEntity<VehiculeDTO> createVehicule(@Valid @RequestBody VehiculeRequestDto vehicule) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(mapper.toDto(vehiculeService.create(mapper.toEntity(vehicule))));
  }

  @PostMapping("/{id}/equipements/{idEquipement}")
  @Operation(summary = "Affecter un équipement à un véhicule")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Équipement affecté au véhicule"),
      @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
  })
  public VehiculeDTO affecterVehiculeAEquipement(
      @PathVariable("id") Long idVehicule,
      @PathVariable Long idEquipement) {
    return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
  }

  @PostMapping("/maintenance")
  @Operation(summary = "Affecter une maintenance à un véhicule")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Maintenance affectée au véhicule"),
      @ApiResponse(responseCode = "400", description = "Description ou immatriculation invalide"),
      @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
  })
  public VehiculeDTO affecterMaintenanceAvehicule(
      @RequestParam String description,
      @RequestParam String immatriculation) {
    return vehiculeService.affecterMaintenanceAvehicule(description, immatriculation);
  }

  @PutMapping("/{id}")
  @Operation(summary = "Modifier un véhicule")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Véhicule modifié"),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
  })
  public VehiculeDTO updateVehicule(
      @Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long id,
      @Valid @RequestBody VehiculeRequestDto vehicule) {
    return mapper.toDto(vehiculeService.update(id, mapper.toEntity(vehicule)));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Supprimer un véhicule")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Véhicule supprimé"),
      @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
  })
  public ResponseEntity<Void> deleteVehicule(
      @Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long id) {
    vehiculeService.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
