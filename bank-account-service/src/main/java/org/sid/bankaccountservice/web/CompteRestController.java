package org.sid.bankaccountservice.web;

import org.sid.bankaccountservice.dto.CompteRequestDTO;
import org.sid.bankaccountservice.dto.CompteResponseDTO;
import org.sid.bankaccountservice.services.CompteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comptes")
public class CompteRestController {
    private final CompteService compteService;

    public CompteRestController(CompteService compteService) {
        this.compteService = compteService;
    }

    @GetMapping
    public List<CompteResponseDTO> comptes() {
        return compteService.listComptes();
    }

    @GetMapping("/{id}")
    public CompteResponseDTO getCompte(@PathVariable String id) {
        return compteService.getCompte(id);
    }

    @PostMapping
    public CompteResponseDTO save(@RequestBody CompteRequestDTO requestDTO) {
        return compteService.addCompte(requestDTO);
    }

    @PutMapping("/{id}")
    public CompteResponseDTO update(@PathVariable String id, @RequestBody CompteRequestDTO requestDTO) {
        return compteService.updateCompte(id, requestDTO);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        compteService.deleteCompte(id);
    }
}
