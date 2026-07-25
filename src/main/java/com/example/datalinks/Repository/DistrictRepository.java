package com.example.datalinks.Repository;

import com.example.datalinks.Nodes.District;
import com.example.datalinks.Nodes.State;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface DistrictRepository extends Neo4jRepository<District,String> {
    @Query("MATCH (d:District {name: $name}) RETURN d")
    Optional<District> findByName(@Param("name") String name);

    List<District> findAll();


}
