package com.cosmocats.marketplace.feature;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
public class FeatureToggleService {

    private final Environment environment;

    public FeatureToggleService(Environment environment) {
        this.environment = environment;
    }

    public boolean isEnabled(String name) {
        return environment.getProperty("feature." + name + ".enabled", Boolean.class, false);
    }
}