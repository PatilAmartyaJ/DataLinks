package com.example.datalinks.Services;

import com.example.datalinks.Repository.CityNodeRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class WikiScrapper {

//    @Autowired
//    private CityNodeRepository cityNodeRepository;
//
//    @Autowired
//    private Neo4jClient neo4jClient;
//
//
//    public static void main(String[] args) {
//        scrapWikipediaDocument("https://en.wikipedia.org/wiki/Satara_(city)");
//    }
//    public static void scrapWikipediaDocument(String exploreurl) {
//        try{
//            String url=exploreurl+"?action=edit";
//
//            Document doc = Jsoup.connect(url).get();
//            // Extract a specific element by class or ID
//            Element element = doc.select("#wpTextbox1").first();
//            String textbox1=element.text();
//            ArrayList<String> matchPatterns= getRegexPatterns();
//
//            String[] regextoAvoid = {"<ref[^>]*>(.*?)</ref>|<ref[^>]*/>","&nbsp;","\\[","\\]","\\{\\{citation .*?\\}\\}"};
////            //<sup>2</sup>
//            textbox1=filterText(textbox1,regextoAvoid);
//            //System.out.println(textbox1);
//           // System.out.println("/n");
//            ArrayList<String> wikiElements=getWikiBlogLines(textbox1);
//            HashMap<String,Integer> levelMap=new LinkedHashMap<>();
//
//            ArrayList<String> wikiBulletPoints=getWikiBulletPoints(wikiElements,matchPatterns,levelMap);
//            System.out.println(levelMap);
//           // [History,  Modern history ,  Geography , Climate, Demographics,  Government and politics ,  Civic administration ,  Civic utilities ,  Economy , Tourism, Culture,  Places to visit ,  Education ,  Notable people , Transport,  Road links ,  Bus links ,  Air links , Railways, See also, References, Further reading]
//            //System.out.println(wikiBulletPoints);
//            ArrayList<String> titlepoints= new ArrayList<>(levelMap.keySet());
//          //  System.out.println(getIntroduction(titlepoints.get(0),textbox1,levelMap));
//          //  System.out.println("==============================================");
//            for(int i=0;i<titlepoints.size()-1;i++){
//                String curr=titlepoints.get(i);
//                String to= titlepoints.get(i+1);
//                String ans=getDescriptionBetween(curr,to,textbox1,levelMap);
//                //System.out.println("For title "+curr+ " description is \n"+ans);
//               // System.out.println("==============================================");
//
//            }
//            System.out.println(getLast(titlepoints.get(titlepoints.size()-1),textbox1,levelMap));
//            getParent(titlepoints,levelMap);
////            String newBox=getDescriptionBetween(list2.get(0),list2.get(1),textbox1,1);
////            System.out.println(newBox);
////            if(newBox!=null){
////                ArrayList<String> list3=findLevel(2,newBox);
////                System.out.println(list3);
////            }
////            for(int i=0;i<arr.length;i++){
////                if(arr[i].trim().length()>0){
////                    if(list2.contains(arr[i].trim())){
////                        System.out.println(getDescriptionBetween(curr, arr[i]));
////                    }
////
////                }
////            }
//
//
//
//
//
//
//
////            List<TreeNode> children=findLevelTwo(root.getLevel(), textbox);
////            for(TreeNode child:children){
////                setContent(child,textbox);
////            }
////            root.setChildren(children);
////            getchildren(children.get(1),children.get(2),textbox);
////            System.out.println("========");
////            root.traverse(root);
//
//
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
//    public static String filterText(String input,String[] regextoAvoid ){
//        for(String regex:regextoAvoid){
//            input=input.replaceAll(regex,"");
//        }
//        return input;
//    }
//    public static ArrayList<String> getWikiBlogLines(String input){
//
//        String[] arr=input.split("\n");
//        ArrayList<String> list=new ArrayList<>(Arrays.asList(arr));
//        return list;
//    }
//
//    public static ArrayList<String> getWikiBulletPoints(ArrayList<String> wikiElements, ArrayList<String> matchPatterns, HashMap<String,Integer> levelMap){
//        ArrayList<String> wikiBulletPoints=new ArrayList<>();
//        for(String wikiElement:wikiElements){
//            for(int i=0;i<matchPatterns.size();i++){
//                Pattern pattern = Pattern.compile(matchPatterns.get(i));
//                // Create a matcher to find the matches
//                Matcher matcher = pattern.matcher(wikiElement);
//                // Create a list to store the matched strings
//
//                // Find and collect matches
//                while (matcher.find()) {
//                    wikiBulletPoints.add(matcher.group(1));
//                    levelMap.put(matcher.group(1),i+1);// group(1) is the content inside the ==
//                }
//
//
//            }
//        }
//        return wikiBulletPoints;
//
//    }
//
//
//    private static String getDescriptionBetween(String curr, String to, String textbox, HashMap<String, Integer> map) {
//        String regex="";
//        for(int i=0;i<map.get(curr)+1;i++)regex+="=";
//        regex+=curr;
//        for(int i=0;i<map.get(curr)+1;i++) regex+="=";
//        regex+="([\\s\\S]*?)";
//        for(int i=0;i<map.get(to)+1;i++) regex+="=";
//        regex+=to;
//        for(int i=0;i<map.get(to)+1;i++) regex+="=";
//
//        Pattern pattern = Pattern.compile(regex);
//        Matcher matcher = pattern.matcher(textbox);
//
//        if (matcher.find()) {
//            return matcher.group(1).trim();
//
//        }
//        return null;
//
//    }
//
//    public static ArrayList<Integer> getParent(ArrayList<String> titlepoints,HashMap<String, Integer> map){
//        Collection<Integer> points=map.values();
//        ArrayList<Integer> levels=new ArrayList<>(points);
//        int n=levels.size();
//        ArrayList<Integer> parents=new ArrayList<>();
//
//        for(int i=n-1;i>=0;i--){
//            int curr_lev= levels.get(i);
//            if(curr_lev==1) parents.add(0,-1);
//           for(int j=i-1;j>=0;j--){
//
//               if(curr_lev!=1 && curr_lev-1==levels.get(j)){
//                   parents.add(0,j);
//                   break;
//               }
//           }
//        }
//
//        return parents;
//
//    }
//
//    public static String getIntroduction(String first,String textbox,HashMap<String,Integer> map){
//        String regex="([\\s\\S]*?)";
//        for(int i=0;i<map.get(first)+1;i++)regex+="=";
//        regex+=first;
//        for(int i=0;i<map.get(first)+1;i++) regex+="=";
//        Pattern pattern = Pattern.compile(regex);
//        Matcher matcher = pattern.matcher(textbox);
//
//        if (matcher.find()) {
//            return matcher.group(1).trim();
//
//        }
//        return null;
//
//    }
//
//    public static String getLast(String last,String textbox,HashMap<String,Integer> map){
//        String regex="";
//        for(int i=0;i<map.get(last)+1;i++)regex+="=";
//        regex+=last;
//        for(int i=0;i<map.get(last)+1;i++) regex+="=";
//        regex+="([\\s\\S]*)";
//
//        Pattern pattern = Pattern.compile(regex);
//        Matcher matcher = pattern.matcher(textbox);
//
//        if (matcher.find()) {
//            return matcher.group(1).trim();
//
//        }
//        return null;
//
//    }
//    public static ArrayList<String> getRegexPatterns(){
//        ArrayList<String> list0fRegex=new ArrayList<>();
//
//        for(int i=1;i<=8;i++){
//            String regex="(?<=^|[^=])";
//            for(int j=1;j<=i+1;j++){
//                regex +="=";
//            }
//            regex +="([^=]+)";
//            for(int j=1;j<=i+1;j++){
//                regex +="=";
//            }
//            regex+= "(?=$|[^=])";
//            list0fRegex.add(regex);
//        }
//        return list0fRegex;
//
//
//    }
//
//    public static ArrayList<String> findLevel(int level, String textArea){
//        String regex="(?<=^|[^=])";
//        for(int i=1;i<=level+1;i++) regex +="=";
//        regex +="([^=]+)";
//        for(int i=1;i<=level+1;i++)regex += "=";
//        regex+="(?=$|[^=])";
//
//        Pattern pattern = Pattern.compile(regex);
//        // Create a matcher to find the matches
//        Matcher matcher = pattern.matcher(textArea);
//        // Create a list to store the matched strings
//        ArrayList<String> matches = new ArrayList<>();
//
//        // Find and collect matches
//        while (matcher.find()) {
//            matches.add(matcher.group(1));  // group(1) is the content inside the ==
//        }
//
//        return matches;
//        // You need to pass (level-1) as parameter level
//    }
//
////    public static void getchildren(TreeNode parent,TreeNode uncle,String textbox){
////        List<TreeNode> children=new ArrayList<>();
//////        "(?<====abc===)(.*?)(?==native==)"
////        String regex="(?<";
////        for(int i=1;i<=parent.getLevel()+1;i++) regex +="=";
////        regex +=parent.getKey();
////        for(int i=1;i<=parent.getLevel();i++) regex +="=";
////        regex+=")(.*?)(?";
////        for(int i=1;i<=uncle.getLevel()+1;i++) regex +="=";
////        regex+= uncle.getKey();
////        for(int i=1;i<=uncle.getLevel();i++) regex +="=";
////        regex+=")";
////        System.out.println(regex);
////        Pattern pattern = Pattern.compile(regex,Pattern.DOTALL);
////        Matcher matcher = pattern.matcher(textbox);
////
////        while (matcher.find()) {
////            System.out.println(matcher.group());
////
////        }
////
////
////    }
////    public static void setContent(TreeNode node,String textBox){
////        int level= node.getLevel();
////        String key="";
////        if(level>=2) {
////            for (int i = 1; i <= level+1; i++) key += "=";
////            key += node.getKey();
////            for (int i = 1; i <= level; i++) key += "=";
////
////            String str = ")(.*?)(?==)";
////            String regex = "(?<";
////            regex += key;
////            regex += str;
////
////
////            Pattern pattern = Pattern.compile(regex,Pattern.DOTALL);
////            Matcher matcher = pattern.matcher(textBox);
////
////            while (matcher.find()) {
////                node.setDescription(matcher.group());
////            }
////        }
////    }
}
