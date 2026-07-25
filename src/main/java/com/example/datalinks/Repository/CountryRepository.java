package com.example.datalinks.Repository;

import com.example.datalinks.Nodes.Country;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CountryRepository extends Neo4jRepository<Country,String> {
}
