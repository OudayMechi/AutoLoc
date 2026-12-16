package tn.esprit.autoloc.autolocapi.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
  java.util.Optional<Vehicule> findByImmatriculation(String immatriculation);

  @Query("""
    select v
    from Vehicule v
    where lower(v.agence.ville) = lower(:ville)
      and v.categorie = :categorie
      and v.statut = :statutVehicule
      and not exists (
        select r.idReservation
        from Reservation r
        where r.vehicule = v
          and r.statut <> :statutAnnulee
          and r.dateDebut <= :dateFin
          and r.dateFin >= :dateDebut
      )
    order by v.idVehicule asc
    """)
  List<Vehicule> findVehiculesDisponibles(
    @Param("ville") String ville,
    @Param("categorie") CategorieVehicule categorie,
    @Param("dateDebut") LocalDate dateDebut,
    @Param("dateFin") LocalDate dateFin,
    @Param("statutVehicule") StatutVehicule statutVehicule,
    @Param("statutAnnulee") StatutReservation statutAnnulee
  );
}
