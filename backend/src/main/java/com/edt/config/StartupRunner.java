package com.edt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.edt.repository.StudentGroupRepository;
import com.edt.service.IcsSynchronizationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class StartupRunner implements CommandLineRunner {

    private final IcsSynchronizationService icsSynchronizationService;
    private final StudentGroupRepository studentGroupRepository;

    @Value("${edt.ics.discovery-enabled:false}")
    private boolean discoveryEnabled;

    @Override
    public void run(String... args) throws Exception {
        if (!discoveryEnabled) {
            log.info("ADE Resource Discovery is DISABLED (edt.ics.discovery-enabled=false). Skipping.");
            return;
        }

        log.info("Startup Check: Verifying ADE Resource Discovery...");

        // if we have no groups with IDs, run discovery
        long groupsWithIds = studentGroupRepository.findAll().stream()
                .filter(g -> g.getAdeResourceId() != null)
                .count();

        if (groupsWithIds == 0) {
            log.info("No mapped student groups found. Triggering initial Resource Discovery...");
            icsSynchronizationService.discoverResources();
        }
    }
}
