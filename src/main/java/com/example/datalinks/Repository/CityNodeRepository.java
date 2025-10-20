package com.example.datalinks.Repository;

import com.example.datalinks.Nodes.CityNode;
import com.example.datalinks.Nodes.District;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CityNodeRepository extends Neo4jRepository<CityNode,String> {
    @Query("MATCH (d:CityNode {name: $name}) RETURN d")
    Optional<CityNode> findByName(@Param("name") String name);
}
