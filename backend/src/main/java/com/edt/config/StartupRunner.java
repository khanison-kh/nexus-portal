package com.edt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.edt.service.IcsSynchronizationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class StartupRunner implements CommandLineRunner {


    private final IcsSynchronizationService icsSynchronizationService;

    @Value("${edt.ics.discovery-enabled:false}")
    private boolean discoveryEnabled;

    @Override
    public void run(String... args) throws Exception {
        if (!discoveryEnabled) {
            log.info("ADE Resource Discovery is DISABLED (edt.ics.discovery-enabled=false). Skipping.");
            return;
        }

        log.info("Startup Check: ADE Resource Discovery is ENABLED. Triggering discovery...");
        icsSynchronizationService.discoverResources();
    }
}
