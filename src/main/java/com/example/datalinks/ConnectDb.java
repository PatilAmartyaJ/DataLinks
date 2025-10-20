package com.example.datalinks;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.GraphDatabase;
import org.springframework.beans.factory.annotation.Value;

public class ConnectDb {
    public static void main(String[] args) {


            // URI examples: "neo4j://localhost", "neo4j+s://xxx.databases.neo4j.io"
            final String dbUri = "neo4j+s://ace4cfcb.databases.neo4j.io";

            final String dbUser = "neo4j";
            final String dbPassword = "uc-sY160R1yiHkyXqoYhD618sThRWGu5qHbGtAjS2JU";

            try (var driver = GraphDatabase.driver(dbUri, AuthTokens.basic(dbUser, dbPassword))) {
                driver.verifyConnectivity();
                System.out.println("Connected to " + dbUri);
            }
        }
}

