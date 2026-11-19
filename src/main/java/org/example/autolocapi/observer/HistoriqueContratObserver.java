package org.example.autolocapi.observer;

import org.example.autolocapi.event.ContratCreatedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class HistoriqueContratObserver {

    @TransactionalEventListener
    public void enregistrerHistorique(ContratCreatedEvent event) {

        System.out.println(
                "Historique : création du contrat "
                        + event.idContrat()
                        + " enregistrée."
        );
    }
}