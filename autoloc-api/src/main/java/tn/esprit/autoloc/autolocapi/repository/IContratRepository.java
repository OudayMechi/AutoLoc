
package tn.esprit.autoloc.autolocapi.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.Contrat;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
  List<Contrat> findByReservation_DateFinBetween(LocalDate dateDebut, LocalDate dateFin);

  List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(String nom, String prenom);

  @Query("""
    select c
    from Contrat c
    where c.valide = true
      and function('timestamp', c.reservation.dateFin) between :maintenant and :echeance
    order by c.reservation.dateFin asc
    """)
  List<Contrat> findValidesArrivantAEcheance(
    @Param("maintenant") LocalDateTime maintenant,
    @Param("echeance") LocalDateTime echeance
  );
}
