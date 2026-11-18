package tn.esprit.autoloc.autolocapi.service;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.web.dto.ContratDTO;

public interface IContratService {
  Contrat create(Contrat contrat);

  Contrat findById(Long id);

  List<Contrat> findAll();

  Contrat update(Long id, Contrat contrat);

  void deleteById(Long id);

  ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

  default Contrat saveContrat(Contrat contrat) {
    return create(contrat);
  }

  default Optional<Contrat> getContratById(Long id) {
    return Optional.ofNullable(findById(id));
  }

  default List<Contrat> getAllContrats() {
    return findAll();
  }

  default void deleteContrat(Long id) {
    deleteById(id);
  }
}
