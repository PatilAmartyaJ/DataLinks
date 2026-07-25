package com.example.datalinks;

import com.example.datalinks.Nodes.State;
import com.example.datalinks.Repository.DistrictRepository;
import com.example.datalinks.Repository.StateRepository;
import com.example.datalinks.Services.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class DataInitializer implements CommandLineRunner  {
    @Autowired
    private CountryService countryService;

    @Autowired
    StateRepository stateRepository;
    @Autowired
    private StateService stateService;
    @Autowired
    private ExploreDistricts exploreDistricts;

    @Autowired
    private WikiNodeService wikiNodeService;
    @Autowired
    private DistrictService districtService;

    @Autowired
    private SourceService SourceService;

    @Override
    public void run(String[] args) throws Exception {
        // Example: Create a country and a state

         if(args[0].equals("States")){
             createStatesInBulk(args);
         }
         else if(args[0].equals("Cities")){
             createCityNodesInBulk(args);
         }
         else if(args[0].equals("Villages")){
             createVillageNodesInBulk(args);
         }
         else if(args[0].equals("Sources")){
             SourceService.createWikiSourceNodesInBulk();
         }
         else if(args[0].equals("DistrictSources")){
             SourceService.createDistrictWikiSourceNodeInBulk();
         }
         else if(args[0].equals("WikiNodes")){
             wikiNodeService.createWikiNodesInBulk();
         }




    }

    public void createStatesInBulk(String[] args){
        File fileobj = new File("src/main/java/com/example/datalinks/Files/States.txt");
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileobj))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append(System.lineSeparator());  // Add each line and a newline
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Convert StringBuilder to String
        String fileContent = content.toString();
        String[] statearr=fileContent.split(",");

        for(String stateString:statearr){
            String stateurl="";
            stateService.createState(stateString,"IN");

            if(stateString.equals("Punjab")){
                stateurl=ProjectConstants.GeneralUrlPrefix+ProjectConstants.CitiesUrlPrefix+"Punjab,_India";
            }
            else if(stateString.equals("Andaman and Nicobar Islands")){
                stateurl=ProjectConstants.GeneralUrlPrefix+ProjectConstants.CitiesUrlPrefix+"the_Andaman_and_Nicobar_Islands";
            }
            else{
                String state_String=stateString.replaceAll(" ","_");
                stateurl=ProjectConstants.GeneralUrlPrefix+ProjectConstants.CitiesUrlPrefix+state_String;
            }
            Optional<State> existingState = stateRepository.findByName(stateString);
            if (existingState.isPresent()) {
                State state = existingState.get();
                state.setStateUrl(stateurl);
                stateRepository.save(state);
            }
            try {
                Document doc= Jsoup.connect(stateurl).get();
                Elements links=doc.select("bdi a");

                for (Element link : links) {
                    String districtUrl=ProjectConstants.GeneralUrlPrefix+link.attr("href");
                    String districtName=retrieveDistrict(districtUrl);
                    if(!districtName.equals("NA")){
                        districtName=districtName.replaceAll("_"," ");
                        districtService.createDistrict(districtName,existingState.get().getId(),districtUrl);
                    }


                }

            }

            catch (IOException e){
                e.printStackTrace();
            }

        }
    }

    public void createCityNodesInBulk(String[] args){
        exploreDistricts.createCityNodesInBulk("Cities");
    }
    public void createVillageNodesInBulk(String[] args){
        exploreDistricts.createCityNodesInBulk("Villages");
    }


    public String retrieveDistrict(String districtUrl){
        String regex=ProjectConstants.regexForDistrict;
        String[] split1 =districtUrl.split(":");
        String[] split2 =split1[2].split(",");
        Pattern pattern=Pattern.compile(regex);
        Matcher matcher=pattern.matcher(split2[0]);
        if(matcher.find()){
            return matcher.group(1);
        }
        return "NA";
    }
}
