package tn.esprit.autoloc.autolocapi.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

  private final IContratRepository contratRepository;

  @Scheduled(cron = "0 0 7 * * *")
  @Transactional(readOnly = true)
  public void identifierContratsArrivantAEcheance() {
    LocalDate aujourdHui = LocalDate.now();
    List<Contrat> contrats = contratRepository.findByReservation_DateFinBetween(
        aujourdHui, aujourdHui.plusDays(1));

    log.info("{} contrat(s) arrivent à échéance sous 48 heures.", contrats.size());
    contrats.forEach(contrat -> log.info(
        "Contrat {} associé à une réservation se terminant le {}.",
        contrat.getIdContrat(), contrat.getReservation().getDateFin()));
  }
}
