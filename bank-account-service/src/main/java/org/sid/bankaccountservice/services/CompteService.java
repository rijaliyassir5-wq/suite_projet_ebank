package org.sid.bankaccountservice.services;

import org.sid.bankaccountservice.dto.CompteRequestDTO;
import org.sid.bankaccountservice.dto.CompteResponseDTO;

import java.util.List;

public interface CompteService {
    CompteResponseDTO addCompte(CompteRequestDTO compteRequestDTO);
    CompteResponseDTO updateCompte(String id, CompteRequestDTO compteRequestDTO);
    CompteResponseDTO getCompte(String id);
    List<CompteResponseDTO> listComptes();
    void deleteCompte(String id);
}
