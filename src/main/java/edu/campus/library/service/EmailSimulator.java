package edu.campus.library.service;

import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedExecutorService;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.logging.Logger;

@ApplicationScoped
public class EmailSimulator {

    private static final Logger LOGGER = Logger.getLogger(EmailSimulator.class.getName());

    @Resource(lookup = "java:app/concurrent/virtual")
    private ManagedExecutorService executor;

    public void sendLoanEmailAsync(long loanId) {

        executor.submit(() -> {

            LOGGER.info("EMAIL TASK STARTED for loan " + loanId);

            try {
                Thread.sleep(500);

                LOGGER.info("EMAIL TASK COMPLETED for loan " + loanId);

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                LOGGER.warning("EMAIL TASK INTERRUPTED for loan " + loanId);
            }
        });
    }
}
