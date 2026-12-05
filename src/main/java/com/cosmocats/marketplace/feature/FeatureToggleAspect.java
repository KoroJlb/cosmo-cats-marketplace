package com.cosmocats.marketplace.feature;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class FeatureToggleAspect {

    private final FeatureToggleService featureToggleService;

    public FeatureToggleAspect(FeatureToggleService featureToggleService) {
        this.featureToggleService = featureToggleService;
    }

    @Around("@annotation(featureToggle)")
    public Object check(ProceedingJoinPoint pjp, FeatureToggle featureToggle) throws Throwable {
        if (!featureToggleService.isEnabled(featureToggle.value())) {
            throw new FeatureNotAvailableException(featureToggle.value());
        }
        return pjp.proceed();
    }
}