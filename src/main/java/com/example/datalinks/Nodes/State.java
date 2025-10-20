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
public class State {
    @Id
    private String id;

    @Property
    private String name;

    @Property
    private String countryId;

    @Property
    private String stateUrl;

    public State(String name) {
       this.id= RandomIDGenerator.generateRandomString(10);
       this.name=name;
    }
}
