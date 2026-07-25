package com.example.datalinks.Nodes;

import com.example.datalinks.RandomIDGenerator;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

@Node
@Getter
@Setter
public class SourceNode {
    @Id
    private String source_node_id;

    @Property
    private String source_name;

    @Property
    private String source_url;

    public SourceNode(String source_name) {
        this.source_node_id= source_name+"_"+RandomIDGenerator.generateRandomString(7);
        this.source_name=source_name;
    }
}

