package com.example.datalinks.Services;

import com.example.datalinks.Nodes.SourceNode;
import com.example.datalinks.Nodes.WikiNode;
import com.example.datalinks.ProjectConstants;
import com.example.datalinks.Repository.SourceRepository;
import com.example.datalinks.Repository.WikiNodeRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@Service
public class WikiNodeService {
    @Autowired
    SourceRepository sourceNodeRepository;

    @Autowired
    private Neo4jClient neo4jClient;
    @Autowired
    private WikiNodeRepository wikiNodeRepository;


    public List<SourceNode> getAllSourceNodes() {
        return sourceNodeRepository.findAll();
    }

   //new Catch we need to add urls of Villages also
    public void createWikiNodesInBulk() throws JsonProcessingException {
        List<SourceNode> sourceNodes = getAllSourceNodes();
        List<SourceNode> excluded = new ArrayList<>();
        List<SourceNode> elementWasNotPresent=new ArrayList<>();
        int[] arr = {0};


        List<String> tillDoneSourceNodeIds = wikiNodeRepository.findTillDoneSourceNodeIds();
        System.out.println(tillDoneSourceNodeIds.size());

//        Set<String> excludedIds = Set.of("Wikipedia_MGCtBIf", "Wikipedia_scPAhHm", "Wikipedia_sjhN9QI", "Wikipedia_qQt94A4");
//
//        List<SourceNode> filtered = getAllSourceNodes().stream()
//                .filter(node -> !excludedIds.contains(node.getSource_node_id()))
//                .toList();


        for (int i =0; i <sourceNodes.size() ; i++) {
            //
//            if(sourceNodes.get(i).getSource_node_id().equals("Wikipedia_FotYYCd")){
//                System.out.println("Index of Wikipedia_FotYYCd is"+i);
//            }
            //8964
            if(sourceNodeRepository.findBySource_node_id(sourceNodes.get(i).getSource_node_id()).isPresent()) {
                if(!tillDoneSourceNodeIds.contains(sourceNodes.get(i).getSource_node_id())){
                    scrapWikipediaDocument(sourceNodeRepository.findBySource_node_id(sourceNodes.get(i).getSource_node_id()).get(), arr, excluded, elementWasNotPresent);
                }

            }
            //Index of Wikipedia_Uk19JWs is 2927
            //Index of Wikipedia_zh9uLTB is 7876
            //Wikipedia_y8UO6gT, Wikipedia_xtIJSNQ
        }

//        System.out.println("Total wikinodes= "+arr[0]);
        for(SourceNode exSourceNode: excluded){
            System.out.println("Excluded wikinodes "+exSourceNode.getSource_node_id());

        }

        for(SourceNode elementWasNotPresentSourceNode: elementWasNotPresent){
            System.out.println("Element was not present "+elementWasNotPresentSourceNode.getSource_node_id());


        }


    }

//    public static void main(String[] args) {
//        scrapWikipediaDocument("https://en.wikipedia.org/wiki/Utraula", new int[]{0});
//
//    }

    public  void scrapWikipediaDocument(SourceNode sourceNode, int[] arr,List<SourceNode> excluded, List<SourceNode> elementWasNotPresent) {
        //, ,
        try {
            String url = sourceNode.getSource_url() + "?action=edit";
           // String url = sourceUrl + "?action=edit";
            Document doc = Jsoup.connect(url).get();
            // Extract a specific element by class or ID
            Element element = doc.select("#wpTextbox1").first();
            if(element!=null && element.hasText()){
                String textbox1 = element.text();
                ArrayList<String> matchPatterns = getRegexPatterns();

                String[] regextoAvoid = {"<ref[^>]*>(.*?)</ref>|<ref[^>]*/>", "&nbsp;", "\\[", "\\]", "\\{\\{citation .*?\\}\\}","\\{\\{anchor\\|(.*?)\\}\\}", "(?s)(?<=^|[^=])== ?See also ?==(?=$|[^=]).*", "(?s)(?<=^|[^=])== ?References ?==(?=$|[^=]).*", "(?s)(?<=^|[^=])== ?External links ?==(?=$|[^=]).*"};
//            //<sup>2</sup>
                textbox1 = filterText(textbox1, regextoAvoid);
                //           System.out.println(textbox1);
                ArrayList<String> wikiElements = getWikiBlogLines(textbox1);

                HashMap<String, Integer> levelMap = new LinkedHashMap<>();

                ArrayList<String> wikiBulletPoints = getWikiBulletPoints(wikiElements, matchPatterns, levelMap);
                List<String> bulletpoints_tobe_modified=wikiBulletPoints.stream()
                        .filter(s -> s.contains("|") || s.contains("{") || s.contains("}") || s.contains("(") || s.contains(")"))
                        .toList();
                String finalTextBox=modifyText(textbox1,bulletpoints_tobe_modified,levelMap);
                // System.out.println(finalTextBox);



                ArrayList<String> titlepoints = new ArrayList<>(levelMap.keySet());
               // System.out.println(titlepoints);

                //System.out.println(levelMap);
                if(titlepoints.size()==0){
                    excluded.add(sourceNode);

                }
                else if (titlepoints.size()!=0 && wikiBulletPoints.size() == levelMap.size() && !containsSoftDuplicates(wikiBulletPoints) && !verifyLevelDiscontinuity(levelMap)) {
                    ArrayList<String> parent_strings = getParentString(levelMap);
                    System.out.println(parent_strings);
                    System.out.println("Title points " + titlepoints.size() + " parents size " + parent_strings.size() + " levelmap size " + levelMap.size());
                    if (titlepoints.size() >= 1) {
                        createWikiNode(ProjectConstants.GeneralIntroTitle, getIntroduction(titlepoints.get(0), finalTextBox, levelMap), sourceNode.getSource_node_id() , levelMap, parent_strings, wikiBulletPoints);
                        arr[0] += titlepoints.size() + 1;
                    }


                    for (int i = 0; i < titlepoints.size() - 1; i++) {
                        String curr = titlepoints.get(i);
                        String to = titlepoints.get(i + 1);
                        String desc = getDescriptionBetween(curr, to, finalTextBox, levelMap);
                       // System.out.println("desc "+desc);
                        createWikiNode(curr, desc, sourceNode.getSource_node_id(), levelMap, parent_strings, wikiBulletPoints);
                    }
                    if (titlepoints.size() >= 1) {
                        //System.out.println(titlepoints.get(titlepoints.size() - 1));
                        //System.out.println(getLast(titlepoints.get(titlepoints.size() - 1),finalTextBox, levelMap));
                        createWikiNode(titlepoints.get(titlepoints.size() - 1), getLast(titlepoints.get(titlepoints.size() - 1), finalTextBox, levelMap), sourceNode.getSource_node_id(), levelMap, parent_strings, wikiBulletPoints);
                    }

                }
           else{
               excluded.add(sourceNode);
            }

            }
            else{
               elementWasNotPresent.add(sourceNode);
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getLast(String last, String textbox, HashMap<String, Integer> map) {
        String regex = "";
        for (int i = 0; i < map.get(last) + 1; i++) regex += "=";
        regex += last;
        for (int i = 0; i < map.get(last) + 1; i++) regex += "=";
        regex += "(.*)";
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(textbox);
        if (matcher.find()) {
            if (matcher.group(1) != null) {
                return matcher.group(1).trim();
            } else {
                return null;
            }

        } else {
            return null;

        }
    }
    public boolean verifyLevelDiscontinuity(HashMap<String,Integer> map){
        List<Integer> levels=new ArrayList<>(map.values());
        Collections.sort(levels);
        for(int i=0;i<levels.size()-1;i++){
            if(Math.abs(levels.get(i)-levels.get(i+1))>1){
                return true;
            }
        }
        return false;
    }

    public String getIntroduction(String first, String textbox, HashMap<String, Integer> map) {
        String regex = "([\\s\\S]*?)";
        for (int i = 0; i < map.get(first) + 1; i++) regex += "=";
        regex += first;
        for (int i = 0; i < map.get(first) + 1; i++) regex += "=";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(textbox);

        if (matcher.find()) {
            if (matcher.group(1) != null) {
                return matcher.group(1).trim();
            } else {
                return null;
            }

        } else {
            return null;

        }

    }
    public boolean containsSoftDuplicates(ArrayList<String> wikibulletPoints){
        HashMap<String,Integer> map=new HashMap<>();
        for(String bulletPoint:wikibulletPoints){

            if(!map.containsKey(bulletPoint.trim())){
                map.put(bulletPoint.trim(),1);
            }
            else{
                return true;
            }
            }

           return false;
    }

    public  String filterText(String input, String[] regextoAvoid) {
        for (String regex : regextoAvoid) {
            input = input.replaceAll(regex, "");
        }
        return input;
    }
    public String modifyText(String input,
                             List<String> toChange,
                             HashMap<String, Integer> map) {

        LinkedHashMap<String, Integer> updatedMap = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : map.entrySet()) {

            String key = entry.getKey();

            String newKey = key
                    .replace("|", " ")
                    .replace("{", " ")
                    .replace("}", " ")
                    .replace(")", " ")
                    .replace("(", " ");

            updatedMap.put(newKey, entry.getValue());

            input = input.replace(key, newKey);
        }

        map.clear();
        map.putAll(updatedMap);

        return input;
    }

    public  ArrayList<String> getWikiBlogLines(String input) {

        String[] arr = input.split("\n");
        ArrayList<String> list = new ArrayList<>(Arrays.asList(arr));
        return list;
    }

    public ArrayList<String> getWikiBulletPoints(ArrayList<String> wikiElements, ArrayList<String> matchPatterns, HashMap<String, Integer> levelMap) {
        ArrayList<String> wikiBulletPoints = new ArrayList<>();
        for (String wikiElement : wikiElements) {
            for (int i = 0; i < matchPatterns.size(); i++) {
                Pattern pattern = Pattern.compile(matchPatterns.get(i));
                // Create a matcher to find the matches
                Matcher matcher = pattern.matcher(wikiElement);
                // Create a list to store the matched strings

                // Find and collect matches
                if (matcher.find()) {
                    wikiBulletPoints.add(matcher.group(1));
//                    System.out.println(wikiElement + " " + matcher.group(1) + " " + matchPatterns.get(i) + " " + i);
                    if (!levelMap.containsKey(matcher.group(1))) {
                        levelMap.put(matcher.group(1), i + 1);// group(1) is the content inside the ==
                    }

                }


            }
        }
        return wikiBulletPoints;

    }


    private  String getDescriptionBetween(String curr, String to, String textbox, HashMap<String, Integer> map) {
        String regex = "";
        for (int i = 0; i < map.get(curr) + 1; i++) regex += "=";
        regex += curr;
        for (int i = 0; i < map.get(curr) + 1; i++) regex += "=";
        regex += "([\\s\\S]*?)";
        for (int i = 0; i < map.get(to) + 1; i++) regex += "=";
        regex += to;
        for (int i = 0; i < map.get(to) + 1; i++) regex += "=";
        //System.out.println(regex);

        Pattern pattern = Pattern.compile(regex,Pattern.DOTALL);
        Matcher matcher = pattern.matcher(textbox);

        if (matcher.find()) {
            if (matcher.group(1) != null) {
                return matcher.group(1).trim();
            } else {
                return null;
            }

        } else {
            return null;

        }

    }


    public ArrayList<String> getRegexPatterns() {
        ArrayList<String> list0fRegex = new ArrayList<>();

        for (int i = 1; i <= 8; i++) {
            // String regex = "(?<=^|[^=])";
            String regex = "(?<![=])";
            for (int j = 1; j <= i + 1; j++) {
                regex += "=";
            }
            regex += "(\\s*([^=]+?)\\s*)";

            for (int j = 1; j <= i + 1; j++) {
                regex += "=";
            }
            //regex += "(?=$|[^=])";
            regex += "(?![=])";
            list0fRegex.add(regex);
        }
        return list0fRegex;


    }

    public  ArrayList<String> getParentString(HashMap<String, Integer> levelmap) {
        ArrayList<String> parents = new ArrayList<>();
        Deque<String> levelDeque = new ArrayDeque<>();
        System.out.println(levelmap);
        for (Map.Entry<String, Integer> entry : levelmap.entrySet()) {
            System.out.println(entry);
            int currentLevel = entry.getValue();
            String currentKey = entry.getKey();

            // Remove elements until deque size matches current level - 1
            while (levelDeque.size() >= currentLevel) {
                levelDeque.removeLast();
            }

            if (currentLevel == 1) {
                parents.add(null);
            } else {
                parents.add(levelDeque.getLast());
            }

            levelDeque.addLast(currentKey);
        }

        return parents;
    }

    public void createWikiNode(String title_name, String content, String source_node_id, HashMap<String, Integer> levelmap, ArrayList<String> parentArr, ArrayList<String> wikiBulletPoints) {
        if (title_name == null || title_name.trim().isEmpty()) return;
        Optional<WikiNode> existingWikiNode = wikiNodeRepository.findByWiki_node_id(source_node_id + "_" + title_name.trim());
        if (existingWikiNode.isPresent()) {
            throw new IllegalArgumentException("A WikiNode with the same title name already exists. in the Source Node with id: " + source_node_id);
        }

        WikiNode wikiNode = new WikiNode(source_node_id, title_name);
        Optional<SourceNode> existingSourceNode = sourceNodeRepository.findBySource_node_id(source_node_id);
        if(title_name.equals(ProjectConstants.GeneralIntroTitle)){
            wikiNode.setLevel_in_blog(1);
        }
        if (existingSourceNode.isPresent()) {
            SourceNode presentSourceNode = existingSourceNode.get();
            wikiNode.setSource_node_id(presentSourceNode.getSource_node_id());
            wikiNode.setContent(content);
            if(!title_name.equals(ProjectConstants.GeneralIntroTitle)){
              wikiNode.setLevel_in_blog(levelmap.get(title_name));
            }
            if (wikiBulletPoints.contains(title_name)) {
                String parent = parentArr.get(wikiBulletPoints.indexOf(title_name));
//                if (parent == null || parent.trim().isEmpty()) {
//                    wikiNode.setParent_wiki_node_id(ProjectConstants.parentNodeIdForNull);
//                } else
                if (parent != null && !parent.trim().isEmpty()) {
                    wikiNode.setParent_wiki_node_id(source_node_id + "_" + parent.trim());
                }

            }
            wikiNodeRepository.save(wikiNode);
            createWikiNodeRelationship(wikiNode.getWiki_node_id(), source_node_id);
        }

    }

    @Transactional
    public void createWikiNodeRelationship(String wikiNodeId, String sourceNodeId) {
        String cypherQuery = "MERGE (w:WikiNode {wiki_node_id: $wikiNodeId}) " +
                "MERGE (s:SourceNode {source_node_id: $sourceNodeId}) " +
                "MERGE (w)-[:BELONGS_TO]->(s)";
        // Run the Cypher query to create the relationship
        Map<String, Object> parameters = Map.of("wikiNodeId", wikiNodeId, "sourceNodeId", sourceNodeId);

        // Execute the query
        neo4jClient.query(cypherQuery)
                .bindAll(parameters)
                .run();
        System.out.println("Relationship between " + wikiNodeId + " and SourceNode " + sourceNodeId + " created.");
    }

}
//https://en.wikipedia.org/wiki/Baruipur