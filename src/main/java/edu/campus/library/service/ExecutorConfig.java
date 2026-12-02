package edu.campus.library.service;

import jakarta.enterprise.concurrent.ManagedExecutorDefinition;
import jakarta.enterprise.context.ApplicationScoped;

@ManagedExecutorDefinition(
        name = "java:app/concurrent/virtual",
        virtual = true
)
@ApplicationScoped
public class ExecutorConfig {
}
