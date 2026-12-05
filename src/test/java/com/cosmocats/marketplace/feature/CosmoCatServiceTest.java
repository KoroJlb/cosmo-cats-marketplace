package com.cosmocats.marketplace.feature;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@EnableAspectJAutoProxy
@SpringBootTest(classes = {CosmoCatService.class, FeatureToggleAspect.class,
        FeatureToggleService.class})
@TestPropertySource(properties = {
        "feature.cosmoCats.enabled=true",
        "feature.kittyProducts.enabled=false"})
class CosmoCatServiceTest {

    @Autowired
    private CosmoCatService service;

    @Test
    void getCosmoCats_whenEnabled_returnsCats() {
        assertFalse(service.getCosmoCats().isEmpty());
    }

    @Test
    void getKittyProducts_whenDisabled_throws() {
        assertThrows(FeatureNotAvailableException.class, () -> service.getKittyProducts());
    }
}