package com.example.datalinks.Services;

import com.example.datalinks.Nodes.Country;
import com.example.datalinks.Nodes.State;
import com.example.datalinks.ProjectConstants;
import com.example.datalinks.Repository.StateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;


@Service
public class StateService {
    @Autowired
    StateRepository stateRepository;
    @Autowired
    private Neo4jClient neo4jClient;

    @Transactional
    public void createState(String name,String countryId) {

        Optional<State> existingState = stateRepository.findByName(name);
        if (existingState.isPresent()) {
            throw new IllegalArgumentException("A State with the same name already exists.");
        }

        State state = new State(name);
        state.setCountryId(countryId);
        stateRepository.save(state);
        System.out.println("State created: " + name);
        createStateRelationship(name,countryId);
    }
    @Transactional
    public void createStateRelationship(String stateName, String countryId) {
        String cypherQuery = "MERGE (s:State {name: $stateName}) " +
                "MERGE (c:Country {id: $countryId}) " +
                "MERGE (s)-[:BELONGS_TO]->(c)";
        // Run the Cypher query to create the relationship
        Map<String, Object> parameters = Map.of("stateName", stateName, "countryId", countryId);

        // Execute the query
        neo4jClient.query(cypherQuery)
                .bindAll(parameters)
                .run();
        System.out.println("Relationship between " + stateName + " and country " + countryId + " created.");
    }

}
