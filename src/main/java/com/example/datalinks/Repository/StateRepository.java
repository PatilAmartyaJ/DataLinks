package com.example.datalinks.Repository;

import com.example.datalinks.Nodes.State;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface StateRepository extends Neo4jRepository<State,String> {

    @Query("MATCH (s:State {name: $name}) RETURN s")
    Optional<State> findByName(@Param("name") String name);

    @Query("MATCH (s:State {id: $id}) RETURN s")
    Optional<State> findById(@Param("id") String id);

}
