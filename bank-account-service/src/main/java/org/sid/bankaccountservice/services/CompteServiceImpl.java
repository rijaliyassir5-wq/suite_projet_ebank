package org.sid.bankaccountservice.services;

import org.sid.bankaccountservice.dto.CompteRequestDTO;
import org.sid.bankaccountservice.dto.CompteResponseDTO;
import org.sid.bankaccountservice.entities.Compte;
import org.sid.bankaccountservice.mappers.CompteMapper;
import org.sid.bankaccountservice.repositories.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CompteServiceImpl implements CompteService {
    private final CompteRepository compteRepository;
    private final CompteMapper compteMapper;

    public CompteServiceImpl(CompteRepository compteRepository, CompteMapper compteMapper) {
        this.compteRepository = compteRepository;
        this.compteMapper = compteMapper;
    }

    @Override
    public CompteResponseDTO addCompte(CompteRequestDTO compteRequestDTO) {
        Compte compte = Compte.builder()
                .id(UUID.randomUUID().toString())
                .createdAt(new Date())
                .balance(compteRequestDTO.getBalance())
                .currency(compteRequestDTO.getCurrency())
                .type(compteRequestDTO.getType())
                .build();
        return compteMapper.fromCompte(compteRepository.save(compte));
    }

    @Override
    public CompteResponseDTO updateCompte(String id, CompteRequestDTO compteRequestDTO) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found"));
        if (compteRequestDTO.getBalance() != null) {
            compte.setBalance(compteRequestDTO.getBalance());
        }
        if (compteRequestDTO.getCurrency() != null) {
            compte.setCurrency(compteRequestDTO.getCurrency());
        }
        if (compteRequestDTO.getType() != null) {
            compte.setType(compteRequestDTO.getType());
        }
        return compteMapper.fromCompte(compteRepository.save(compte));
    }

    @Override
    public CompteResponseDTO getCompte(String id) {
        return compteMapper.fromCompte(compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found")));
    }

    @Override
    public List<CompteResponseDTO> listComptes() {
        return compteRepository.findAll().stream().map(compteMapper::fromCompte).toList();
    }

    @Override
    public void deleteCompte(String id) {
        compteRepository.deleteById(id);
    }
}
