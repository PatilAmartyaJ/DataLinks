package com.example.datalinks.Services;

import com.example.datalinks.Nodes.District;
import com.example.datalinks.Nodes.State;
import com.example.datalinks.ProjectConstants;
import com.example.datalinks.Repository.DistrictRepository;
import com.example.datalinks.Repository.StateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DistrictService {
    @Autowired
    DistrictRepository districtRepository;

    @Autowired
    StateRepository stateRepository;

    @Autowired
    Neo4jClient neo4jClient;

    @Transactional
    public void createDistrict(String name,String stateId,String exploreUrl) {
        if(name==null || name.trim().length()==0)return;
        Optional<District> existingDistrict = districtRepository.findByName(name);
        if (existingDistrict.isPresent()) {
            District district = existingDistrict.get();
            if(district.getStateId().equals(stateId)) {
                throw new IllegalArgumentException("A District with the same name already exists. in the state with id: " + stateId);
            }

        }

        District district = new District(name,stateId);
        Optional<State> existingState=stateRepository.findById(stateId);
        if(existingState.isPresent()){
            State existingstate=existingState.get();
            district.setCountryId(existingstate.getCountryId());
            district.setExploreUrl(exploreUrl);
            district.setDistrictUrl(ProjectConstants.GeneralUrlPrefix+"/wiki/"+name+"_district");
            districtRepository.save(district);
            createDistrictRelationship(district.getId(), stateId);
        }


    }


    @Transactional
    public void createDistrictRelationship(String districtId,String stateId){
        String cypherQuery = "MERGE (d:District {id: $districtId}) " +
                "MERGE (s:State {id: $stateId}) " +
                "MERGE (d)-[:BELONGS_TO]->(s)";
        // Run the Cypher query to create the relationship
        Map<String, Object> parameters = Map.of("districtId", districtId, "stateId", stateId);

        // Execute the query
        neo4jClient.query(cypherQuery)
                .bindAll(parameters)
                .run();
        System.out.println("Relationship between " + districtId + " and state " + stateId + " created.");
    }

}
