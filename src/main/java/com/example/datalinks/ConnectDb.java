package com.example.datalinks;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.GraphDatabase;
import org.springframework.beans.factory.annotation.Value;

public class ConnectDb {
    public static void main(String[] args) {


            // URI examples: "neo4j://localhost", "neo4j+s://xxx.databases.neo4j.io"
            final String dbUri = "neo4j+s://406ca769.databases.neo4j.io";

            final String dbUser = "406ca769";
            final String dbPassword = "1FA9-G4V2qVnyh0lPJHlgCgtCB4oFYY0UcP8V_bg6d4";

            try (var driver = GraphDatabase.driver(dbUri, AuthTokens.basic(dbUser, dbPassword))) {
                driver.verifyConnectivity();
                System.out.println("Connected to " + dbUri);
            }
        }
}

