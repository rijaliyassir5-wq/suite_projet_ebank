package org.sid.bankaccountservice.repositories;

import org.sid.bankaccountservice.entities.Compte;
import org.sid.bankaccountservice.enums.TypeCompte;
import org.springframework.data.rest.core.config.Projection;

@Projection(name = "p1", types = Compte.class)
public interface CompteProj {
    String getId();
    TypeCompte getType();
    Double getBalance();
}
