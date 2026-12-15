package org.sid.bankaccountservice.web;

import org.sid.bankaccountservice.dto.CompteRequestDTO;
import org.sid.bankaccountservice.dto.CompteResponseDTO;
import org.sid.bankaccountservice.services.CompteService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class CompteGraphqlController {
    private final CompteService compteService;

    public CompteGraphqlController(CompteService compteService) {
        this.compteService = compteService;
    }

    @QueryMapping
    public List<CompteResponseDTO> accountsList() {
        return compteService.listComptes();
    }

    @QueryMapping
    public CompteResponseDTO accountById(@Argument String id) {
        return compteService.getCompte(id);
    }

    @MutationMapping
    public CompteResponseDTO addAccount(@Argument CompteRequestDTO account) {
        return compteService.addCompte(account);
    }

    @MutationMapping
    public CompteResponseDTO updateAccount(@Argument String id, @Argument CompteRequestDTO account) {
        return compteService.updateCompte(id, account);
    }

    @MutationMapping
    public Boolean deleteAccount(@Argument String id) {
        compteService.deleteCompte(id);
        return true;
    }
}
