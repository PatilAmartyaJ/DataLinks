package com.example.datalinks.Nodes;

import com.example.datalinks.RandomIDGenerator;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

import java.util.ArrayList;

@Node
@Getter
@Setter
public class CityNode {
    @Id
    private String id;
    @Property
    private String name;
    @Property
    private String cityUrl;
    @Property
    private String districtId;


    public CityNode(String name, String districtId) {
        this.id = RandomIDGenerator.generateRandomString(12);
        this.name = name;
        this.districtId = districtId;
    }
}
