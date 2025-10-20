package com.example.datalinks.Nodes;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

@Node
@Getter
@Setter
public class Country {
    @Id
    private String id;
    @Property
    private String name;

    public Country(String id, String name) {
        this.id = id;
        this.name=name;
    }

}
