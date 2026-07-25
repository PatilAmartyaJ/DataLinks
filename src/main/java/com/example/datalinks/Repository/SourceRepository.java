package com.example.datalinks.Repository;

import com.example.datalinks.Nodes.SourceNode;
import com.example.datalinks.Nodes.State;
import com.example.datalinks.Nodes.WikiNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SourceRepository extends Neo4jRepository<SourceNode,String> {
    @Query("MATCH (n:SourceNode) RETURN n ORDER BY n.source_url ASC")
    List<SourceNode> findAll();

    @Query("MATCH (source:SourceNode {name: $name}) RETURN source")
    Optional<SourceNode> findByName(@Param("name") String name);

    @Query("MATCH (source:SourceNode {source_node_id: $source_node_id}) RETURN source")
    Optional<SourceNode> findBySource_node_id(@Param("source_node_id") String source_node_id);


    @Query("MATCH (source:SourceNode {source_url: $source_url}) RETURN source")
    Optional<SourceNode> findBySource_url(@Param("source_url") String source_url);
}
