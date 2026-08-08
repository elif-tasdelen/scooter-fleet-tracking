package com.internship.scooterfleet.config;
import java.io.InputStream;
import java.util.List;
import com.internship.scooterfleet.model.Region;
import java.util.Arrays;
import tools.jackson.databind.ObjectMapper;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RegionLoader implements CommandLineRunner {

@Override
public void  run(String... args ){
    ObjectMapper objectMapper = new ObjectMapper();
    InputStream inputStream = getClass().getClassLoader().getResourceAsStream("regions.json");
    Region[] regionArray = objectMapper.readValue(inputStream, Region[].class);
    this.regions = Arrays.asList(regionArray);
    System.out.println("Loaded region count: " + regions.size());
}

private List<Region> regions;
public  List<Region> getRegions() {
    return regions;
}
}