package edu.campus.library;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.annotation.sql.DataSourceDefinition;

@DataSourceDefinition(
        name = "java:app/jdbc/LibraryDS",
        className = "org.postgresql.ds.PGSimpleDataSource",
        serverName = "${env.DB_HOST:localhost}",
        portNumber = 5432,
        databaseName = "library",
        user = "library",
        password = "library"
)

@ApplicationScoped
public class DataSourceConfig { }