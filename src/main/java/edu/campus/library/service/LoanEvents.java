package edu.campus.library.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jms.JMSConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSDestinationDefinition;
import jakarta.jms.Queue;
import jakarta.annotation.Resource;

@JMSDestinationDefinition(
        name = "java:/jms/queue/loan-events",
        interfaceName = "jakarta.jms.Queue"
)
@ApplicationScoped
public class LoanEvents {

    @Inject
    @JMSConnectionFactory("java:/ConnectionFactory")
    private JMSContext context;

    @Resource(lookup = "java:/jms/queue/loan-events")
    private Queue queue;

    public void loanCreated(long loanId) {

        String message = """
                {"event":"LOAN_CREATED","loanId":%d}
                """.formatted(loanId).trim();

        context.createProducer().send(queue, message);
    }
}
