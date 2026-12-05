package com.cosmocats.marketplace.feature;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CosmoCatService {

    @FeatureToggle("cosmoCats")
    public List<String> getCosmoCats() {
        return List.of("Luna", "Comet", "Nebula");
    }

    @FeatureToggle("kittyProducts")
    public List<String> getKittyProducts() {
        return List.of("Star Yarn Mini");
    }
}