package tn.esprit.autoloc.autolocapi.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.service.IReservationService;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationDto;
import tn.esprit.autoloc.autolocapi.web.mapper.ReservationMapper;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationWithContratRequestDTO;

@RestController @RequestMapping("/reservations") @RequiredArgsConstructor
@Tag(name = "Réservations", description = "Gestion des réservations")
public class ReservationController {
  private final IReservationService reservationService;
  private final ReservationMapper reservationMapper;
  private final IReservationRepository reservationRepository;

  @GetMapping("/recherche/client-vehicule")
  @Operation(summary = "Rechercher les réservations d'un client pour un véhicule par date de fin")
  public List<ReservationDto> reservationsDuClientPourVehicule(
    @RequestParam Long clientId,
    @RequestParam Long vehiculeId,
    @RequestParam LocalDate dateDebut,
    @RequestParam LocalDate dateFin
  ) {
    verifierPeriode(dateDebut, dateFin);
    return reservationRepository.findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
      clientId, vehiculeId, dateDebut, dateFin
    ).stream().map(reservationMapper::toDto).toList();
  }

  private void verifierPeriode(LocalDate dateDebut, LocalDate dateFin) {
    if (dateDebut.isAfter(dateFin)) {
      throw new org.springframework.web.server.ResponseStatusException(
        org.springframework.http.HttpStatus.BAD_REQUEST, "La date de début doit précéder ou égaler la date de fin."
      );
    }
  }

  @GetMapping @Operation(summary = "Lister les réservations") @ApiResponse(responseCode = "200", description = "Liste des réservations")
  public List<ReservationDto> findAll() { return reservationService.getAllReservations().stream().map(reservationMapper::toDto).toList(); }
  @GetMapping("/{id}") @Operation(summary = "Consulter une réservation") @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservation trouvée"), @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
  public ReservationDto findById(@PathVariable Long id) { return reservationMapper.toDto(reservationService.getReservationById(id)); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Créer une réservation") @ApiResponses({@ApiResponse(responseCode = "201", description = "Réservation créée"), @ApiResponse(responseCode = "400", description = "Données invalides")})
  public ReservationDto create(@Valid @RequestBody ReservationDto dto) { return reservationMapper.toDto(reservationService.saveReservation(reservationMapper.toEntity(dto))); }
  @PutMapping("/{id}") @Operation(summary = "Modifier une réservation") @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservation modifiée"), @ApiResponse(responseCode = "404", description = "Réservation introuvable"), @ApiResponse(responseCode = "400", description = "Données invalides")})
  public ReservationDto update(@PathVariable Long id, @Valid @RequestBody ReservationDto dto) { return reservationMapper.toDto(reservationService.updateReservation(id, reservationMapper.toEntity(dto))); }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Supprimer une réservation") @ApiResponses({@ApiResponse(responseCode = "204", description = "Réservation supprimée"), @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
  public void delete(@PathVariable Long id) { reservationService.deleteReservation(id); }
  @PutMapping("/{id}/client")
  public ReservationResponseDTO affecterAClient(
    @PathVariable Long id,
    @RequestParam String nom,
    @RequestParam String prenom
  ) {
    return reservationService.affecterReservationAClient(id, nom, prenom);
  }
  @PostMapping("/with-contract")
  @ResponseStatus(HttpStatus.CREATED)
  public ReservationResponseDTO creerAvecContrat(@Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
    return reservationService.creerReservationEtContratAssocie(requestDTO);
  }
}