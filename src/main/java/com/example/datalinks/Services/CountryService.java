package com.example.datalinks.Services;

import com.example.datalinks.Nodes.Country;
import com.example.datalinks.Repository.CountryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CountryService {
    @Autowired
    private CountryRepository countryRepository;

    public void createCountry(String id, String name) {
        Country country = new Country(id, name);
        countryRepository.save(country);
        System.out.println("Country created: " + name);
    }

}
