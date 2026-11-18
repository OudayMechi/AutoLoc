package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import tn.esprit.autoloc.autolocapi.domain.Client;

public interface IClientRepository extends JpaRepository<Client, Long> {
  List<Client> findAllByNomAndPrenom(String nom, String prenom);
}
