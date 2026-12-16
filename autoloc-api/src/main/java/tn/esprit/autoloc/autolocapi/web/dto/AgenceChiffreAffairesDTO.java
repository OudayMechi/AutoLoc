package tn.esprit.autoloc.autolocapi.web.dto;

import java.math.BigDecimal;

public record AgenceChiffreAffairesDTO(Long agenceId, String agenceNom, BigDecimal chiffreAffaires) {}
