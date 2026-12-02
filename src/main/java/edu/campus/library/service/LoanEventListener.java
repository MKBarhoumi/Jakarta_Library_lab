package edu.campus.library.service;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;
import java.util.logging.Logger;

@MessageDriven(
        activationConfig = {
                @ActivationConfigProperty(
                        propertyName = "destinationLookup",
                        propertyValue = "java:/jms/queue/loan-events"
                ),
                @ActivationConfigProperty(
                        propertyName = "destinationType",
                        propertyValue = "jakarta.jms.Queue"
                )
        }
)
public class LoanEventListener implements MessageListener {

    private static final Logger LOGGER =
            Logger.getLogger(LoanEventListener.class.getName());

    @Override
    public void onMessage(Message message) {

        try {
            if (message instanceof TextMessage textMessage) {

                String body = textMessage.getText();

                LOGGER.info(
                        "JMS LOAN EVENT RECEIVED: " + body
                );
            }

        } catch (Exception exception) {

            LOGGER.severe(
                    "Could not process loan event: "
                            + exception.getMessage()
            );

            throw new RuntimeException(exception);
        }
    }
}
