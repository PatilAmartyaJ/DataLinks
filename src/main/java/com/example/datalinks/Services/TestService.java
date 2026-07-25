package com.example.datalinks.Services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

@Service
public class TestService {

    @Autowired
    private Neo4jClient neo4jClient;



    public void testConnection() {
        // Define a simple Cypher query
        String cypherQuery = "RETURN 'Hello, Neo4j!' AS message";

        // Execute the query and fetch the result
        String message = neo4jClient.query(cypherQuery)
                .fetchAs(String.class) // Map the result to a String
                .one()                 // Fetch a single result
                .orElse("Failed to connect to Neo4j"); // Handle the case where no result is returned

        // Print the result to the console
        System.out.println(message);
    }

}
