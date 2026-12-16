package tn.esprit.autoloc.autolocapi.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;
import tn.esprit.autoloc.autolocapi.service.IContratService;
import tn.esprit.autoloc.autolocapi.web.dto.ContratDTO;
import tn.esprit.autoloc.autolocapi.web.mapper.ContratMapper;
import java.time.LocalDate;

@RestController @RequestMapping("/contrats") @RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats de location")
public class ContratController {
  private final IContratService contratService;
  private final ContratMapper contratMapper;
  private final IContratRepository contratRepository;

  @GetMapping("/recherche/client")
  @Operation(summary = "Rechercher les contrats d'un client par nom et prénom")
  public List<ContratDTO> contratsDuClient(@RequestParam String nom, @RequestParam String prenom) {
    return contratRepository.findByReservation_Client_NomAndReservation_Client_Prenom(nom, prenom)
      .stream().map(contratMapper::toDto).toList();
  }

  @GetMapping("/echeance")
  @Operation(summary = "Lister les contrats valides arrivant à échéance sous N heures")
  public List<ContratDTO> contratsArrivantAEcheance(@RequestParam int heures) {
    if (heures <= 0) {
      throw new org.springframework.web.server.ResponseStatusException(
        org.springframework.http.HttpStatus.BAD_REQUEST, "Le nombre d'heures doit être strictement positif."
      );
    }
    java.time.LocalDateTime maintenant = java.time.LocalDateTime.now();
    return contratRepository.findValidesArrivantAEcheance(maintenant, maintenant.plusHours(heures))
      .stream().map(contratMapper::toDto).toList();
  }

  @GetMapping @Operation(summary = "Lister les contrats") @ApiResponse(responseCode = "200", description = "Liste des contrats")
  public List<ContratDTO> findAll() { return contratService.findAll().stream().map(contratMapper::toDto).toList(); }
  @GetMapping("/{id}") @Operation(summary = "Consulter un contrat") @ApiResponses({@ApiResponse(responseCode = "200", description = "Contrat trouvé"), @ApiResponse(responseCode = "404", description = "Contrat introuvable")})
  public ContratDTO findById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) { return contratMapper.toDto(contratService.findById(id)); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Créer un contrat") @ApiResponses({@ApiResponse(responseCode = "201", description = "Contrat créé"), @ApiResponse(responseCode = "400", description = "Données invalides")})
  public ContratDTO create(@Valid @RequestBody ContratDTO dto) { return contratMapper.toDto(contratService.create(contratMapper.toEntity(dto))); }
  @PutMapping("/{id}") @Operation(summary = "Modifier un contrat") @ApiResponses({@ApiResponse(responseCode = "200", description = "Contrat modifié"), @ApiResponse(responseCode = "404", description = "Contrat introuvable"), @ApiResponse(responseCode = "400", description = "Données invalides")})
  public ContratDTO update(@PathVariable Long id, @Valid @RequestBody ContratDTO dto) { return contratMapper.toDto(contratService.update(id, contratMapper.toEntity(dto))); }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Supprimer un contrat") @ApiResponses({@ApiResponse(responseCode = "204", description = "Contrat supprimé"), @ApiResponse(responseCode = "404", description = "Contrat introuvable")})
  public void delete(@PathVariable Long id) { contratService.deleteById(id); }
  @PostMapping("/affecter-reservation")
  @ResponseStatus(HttpStatus.CREATED)
  public ContratDTO affecterAReservation(
    @RequestParam LocalDate dateSignature,
    @RequestParam LocalDate dateDebut,
    @RequestParam LocalDate dateFin
  ) {
    return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
  }
}