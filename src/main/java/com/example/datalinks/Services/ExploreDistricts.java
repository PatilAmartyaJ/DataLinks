package com.example.datalinks.Services;

import com.example.datalinks.Nodes.CityNode;
import com.example.datalinks.Nodes.District;
import com.example.datalinks.Nodes.State;
import com.example.datalinks.ProjectConstants;
import com.example.datalinks.Repository.CityNodeRepository;
import com.example.datalinks.Repository.DistrictRepository;
import jakarta.transaction.Transactional;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ExploreDistricts {
    //create CityNodes in Bulk service
    @Autowired
    private DistrictRepository districtRepository;

    @Autowired
    private CityNodeRepository cityNodeRepository;
    @Autowired
    private Neo4jClient neo4jClient;

    public List<District> getAllDistricts() {
        return districtRepository.findAll();
    }

    public void createCityNodesInBulk(String scrapElement) {
       List<District> districts=getAllDistricts();
        System.out.println(districts.size());
        int total=0;
       if(scrapElement.equals("Cities")){
           for (District district : districts) {
               String district_explore_Url=district.getExploreUrl();
               try {
                   Document doc = Jsoup.connect(district_explore_Url).get();
                   Elements links = doc.select("div.mw-category-group li a");
                   for (Element link : links) {
                       String cityName=citiNameExtractor(link.attr("href")) ;
                       String cityUrl= ProjectConstants.GeneralUrlPrefix+link.attr("href");
                       if(!cityName.equals("NA")){
                           System.out.println(cityName);
                           createCityNode(cityName,district.getId(),cityUrl);
                           total++;
                       }
                   }
               }

               catch (Exception e) {
                   e.printStackTrace();}
           }
       }
       if(scrapElement.equals("Villages")){
           for (District district : districts) {
               String district_name=district.getName();
               String district_explore_Url=ProjectConstants.GeneralUrlPrefix+ProjectConstants.villagesUrlPrefix+district_name+"_district";
               try {
                   Document doc = Jsoup.connect(district_explore_Url).get();
                   Elements links = doc.select("div.mw-category-group li a");
                   for (Element link : links) {
                       String cityName=citiNameExtractor(link.attr("href")) ;
                       String cityUrl= ProjectConstants.GeneralUrlPrefix+link.attr("href");
                       if(!cityName.equals("NA")){
                           System.out.println(cityName);
                           createCityNode(cityName,district.getId(),cityUrl);
                           total++;
                       }
                   }
               }

               catch (Exception e) {
                   e.printStackTrace();}
           }
       }

        System.out.println(total);

    }
    public String citiNameExtractor(String cityUrl){
        if(cityUrl==null) return "NA";
        String[] arr=cityUrl.split(":");
        if(arr.length==1){
            String[] arr2=arr[0].split("/");
            if(arr2.length==3){
                return arr2[2].replace("_"," ");
            }
        }
        return "NA";
    }


    public void createCityNode(String name, String districtId,String cityUrl) {
        if(name==null || name.trim().isEmpty())return;
        Optional<CityNode> existingCityNode=cityNodeRepository.findByName(name);
        if (existingCityNode.isPresent()) {
            CityNode cityNode = existingCityNode.get();
            if(cityNode.getDistrictId().equals(districtId)) {
                throw new IllegalArgumentException("A cityNode with the same name already exists. in the district with id: " + districtId);
            }
        }

        CityNode cityNode = new CityNode(name,districtId);
        Optional<District> existingDistrict=districtRepository.findById(districtId);
        if(existingDistrict.isPresent()){
            District existingdistrict=existingDistrict.get();
            cityNode.setDistrictId(existingdistrict.getId());
            cityNode.setCityUrl(cityUrl);
            cityNodeRepository.save(cityNode);
            createCityNodeRelationship(cityNode.getId(), districtId);
        }

    }
    @Transactional
    public void createCityNodeRelationship(String cityId,String districtId){
        String cypherQuery = "MERGE (c:CityNode {id: $cityId}) " +
                "MERGE (d:District {id: $districtId}) " +
                "MERGE (c)-[:BELONGS_TO]->(d)";
        // Run the Cypher query to create the relationship
        Map<String, Object> parameters = Map.of("cityId", cityId, "districtId", districtId);

        // Execute the query
        neo4jClient.query(cypherQuery)
                .bindAll(parameters)
                .run();
        System.out.println("Relationship between " + cityId + " and District " + districtId + " created.");
    }
}
