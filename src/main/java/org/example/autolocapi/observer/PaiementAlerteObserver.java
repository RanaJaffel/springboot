package org.example.autolocapi.observer;

import org.example.autolocapi.event.ContratCreatedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PaiementAlerteObserver {

    @TransactionalEventListener
    public void preparerSuiviPaiement(ContratCreatedEvent event) {

        System.out.println(
                "Paiement : suivi à préparer pour le contrat "
                        + event.idContrat()
                        + " - Montant : "
                        + event.montantTotal()
        );
    }
}