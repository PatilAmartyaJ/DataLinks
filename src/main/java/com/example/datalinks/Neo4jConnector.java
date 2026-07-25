package com.example.datalinks;
import org.neo4j.driver.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Neo4jConnector {
    private static Neo4jConnector ourInstance = null;
    private static Driver driver;
    private static Session session;

    static final String NEO4J_URI = PropertyReader.getCurrentInstance().getAppProperty("NEO4J_URI");  // URI of Neo4j (e.g., bolt://localhost:7687)
    static final String NEO4J_USERNAME = PropertyReader.getCurrentInstance().getAppProperty("NEO4J_USERNAME");
    static final String NEO4J_PASSWORD = PropertyReader.getCurrentInstance().getAppProperty("NEO4J_PASSWORD");

    public static Neo4jConnector getInstance() {
        if (ourInstance == null)
            ourInstance = new Neo4jConnector();
        return ourInstance;
    }

    private Neo4jConnector() {
        // Establish connection to the Neo4j database using the provided credentials
        driver = GraphDatabase.driver(NEO4J_URI, AuthTokens.basic(NEO4J_USERNAME, NEO4J_PASSWORD));

        // Testing the connection and fetching the Neo4j version
        try (Session testSession = driver.session()) {
            String version = testSession.run("RETURN apoc.version() AS version")
                    .single()
                    .get("version")
                    .asString();
            System.out.println("Connected to Neo4j. Version: " + version);
        }
    }

    public Session getSession() {
        if (session == null) {
            session = driver.session();
        }
        return this.session;
    }

    public void close() {
        if (session != null) {
            session.close();
        }
        if (driver != null) {
            driver.close();
        }
    }

    public Driver getDriver() {
        return driver;
    }
}
