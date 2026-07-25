package com.example.datalinks.Repository;


import com.example.datalinks.Nodes.WikiNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface WikiNodeRepository extends Neo4jRepository<WikiNode,String> {

    List<WikiNode> findAll();

    @Query("MATCH (w:WikiNode {wiki_node_id: $wiki_node_id}) RETURN w")
    Optional<WikiNode> findByWiki_node_id(@Param("wiki_node_id") String wiki_node_id);

    @Query("MATCH (n:WikiNode) RETURN DISTINCT n.source_node_id AS sourceNodeIds")
    List<String> findTillDoneSourceNodeIds();

}
