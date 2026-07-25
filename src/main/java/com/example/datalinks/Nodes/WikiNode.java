package com.example.datalinks.Nodes;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

@Node
@Getter
@Setter
public class WikiNode {
    @Id
    private String wiki_node_id;

    @Property
    private String parent_wiki_node_id;

    @Property
    private String source_node_id;

    @Property
    private String title_name;

    @Property
    private String direct_url;

    @Property
    private int level_in_blog;

    @Property
    private String content;

    public WikiNode(String source_node_id, String title_name){
        this.wiki_node_id=source_node_id+"_"+title_name.trim();
    }




}
