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
public class District {
    @Id
    private String id;
    @Property
    private String name;
    @Property
    private String countryId;
    @Property
    private String stateId;
    @Property
    private String districtUrl;
    @Property
    private String exploreUrl;

    public District(String name, String stateId) {
        this.id = RandomIDGenerator.generateRandomString(11);
        this.name = name;
        this.stateId = stateId;
    }

}
