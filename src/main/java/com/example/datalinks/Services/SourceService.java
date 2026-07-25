package com.example.datalinks.Services;

import com.example.datalinks.Nodes.CityNode;
import com.example.datalinks.Nodes.District;
import com.example.datalinks.Nodes.SourceNode;
import com.example.datalinks.Nodes.State;
import com.example.datalinks.ProjectConstants;
import com.example.datalinks.Repository.CityNodeRepository;
import com.example.datalinks.Repository.DistrictRepository;
import com.example.datalinks.Repository.SourceRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SourceService {
    @Autowired
    CityNodeRepository cityNodeRepository;

    @Autowired
    DistrictRepository districtRepository;
    @Autowired
    SourceRepository sourceRepository;
    @Autowired
    private Neo4jClient neo4jClient;


    public List<CityNode> getAllCityNodes() {

        return cityNodeRepository.findAll();
    }

    public List<District> getAllDistrictNodes(){
        return districtRepository.findAll();
    }
    public void createWikiSourceNodesInBulk(){
        List<CityNode> cityNodes=getAllCityNodes();
        List<String> cantBePrinted=new ArrayList<String>();
        System.out.println("City Node size= "+cityNodes.size());
        int total=0;
        for (CityNode cityNode : cityNodes) {
            try {
              createSourceNode("Wikipedia",cityNode);
              total++;
            }
            catch (Exception e) {
                System.out.println("Source Node cannot be created for this CityNode" +cityNode.getName()+" "+cityNode.getCityUrl()+" "+cityNode.getDistrictId());
                cantBePrinted.add(cityNode.getName());
                }
        }
        System.out.println("canbe printed cityNodes= "+cantBePrinted);
        System.out.println("Source node size= "+total);

    }

   public void createDistrictWikiSourceNodeInBulk(){
       List<District> districtNodes=getAllDistrictNodes();
       List<String> cantBePrinted=new ArrayList<String>();
       System.out.println("District Node size= "+districtNodes.size());
       int total=0;
       for (District district : districtNodes) {
           try {
               createSourceNode("Wikipedia",district);
               total++;
           }
           catch (Exception e) {
               e.printStackTrace();
               System.out.println("Source Node cannot be created for this DistrictNode " +district.getName()+" "+district.getDistrictUrl()+" "+district.getId());
               cantBePrinted.add(district.getName());
           }
       }
       System.out.println("canbe printed cityNodes= "+cantBePrinted);
       System.out.println("Source node size= "+total);
   }

    public void createSourceNode(String source_name,District district) {

        Optional<SourceNode> existingSource = sourceRepository.findBySource_url(district.getDistrictUrl());

        if (existingSource.isPresent()) {
            throw new IllegalArgumentException("A Source with the same url already exists.");
        }

        SourceNode sourceNode = new SourceNode(source_name);
        sourceNode.setSource_url(district.getDistrictUrl());
        sourceRepository.save(sourceNode);
        System.out.println("Source Created: " + source_name);
        createSourceNodeRelationship(sourceNode.getSource_node_id(),0, district.getId());
    }
    public void createSourceNode(String source_name,CityNode cityNode) {

        Optional<SourceNode> existingSource = sourceRepository.findBySource_url(cityNode.getCityUrl());

        if (existingSource.isPresent()) {
            throw new IllegalArgumentException("A Source with the same url already exists.");
        }

        SourceNode sourceNode = new SourceNode(source_name);
        sourceNode.setSource_url(cityNode.getCityUrl());
        sourceRepository.save(sourceNode);
        System.out.println("Source Created: " + source_name);
        createSourceNodeRelationship(sourceNode.getSource_node_id(), cityNode.getId());
    }




    @Transactional
    public void createSourceNodeRelationship(String sourceNodeId,int parameter, String districtNodeId) {
        String cypherQuery = "MERGE (source:SourceNode {source_node_id: $sourceNodeId}) " +
                "MERGE (d:District {id: $districtNodeId}) " +
                "MERGE (source)-[:BELONGS_TO]->(d)";
        // Run the Cypher query to create the relationship
        Map<String, Object> parameters = Map.of("sourceNodeId", sourceNodeId, "districtNodeId", districtNodeId);

        // Execute the query
        try {
            neo4jClient.query(cypherQuery)
                    .bindAll(parameters)
                    .run();
            System.out.println("Relationship between " + sourceNodeId + " and District " + districtNodeId + " created.");
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
    @Transactional
    public void createSourceNodeRelationship(String sourceNodeId, String cityNodeId) {
        String cypherQuery = "MERGE (source:SourceNode {source_node_id: $sourceNodeId}) " +
                "MERGE (c:CityNode {id: $cityNodeId}) " +
                "MERGE (source)-[:BELONGS_TO]->(c)";
        // Run the Cypher query to create the relationship
        Map<String, Object> parameters = Map.of("sourceNodeId", sourceNodeId, "cityNodeId", cityNodeId);

        // Execute the query
        neo4jClient.query(cypherQuery)
                .bindAll(parameters)
                .run();
        System.out.println("Relationship between " + sourceNodeId + " and cityNode " + cityNodeId + " created.");
    }
}
