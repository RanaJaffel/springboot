package org.example.autolocapi.observer;

import org.example.autolocapi.event.ContratCreatedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationClientObserver {

    @TransactionalEventListener
    public void notifierClient(ContratCreatedEvent event) {

        System.out.println(
                "Notification : contrat créé "
                        + event.idContrat()
        );
    }
}