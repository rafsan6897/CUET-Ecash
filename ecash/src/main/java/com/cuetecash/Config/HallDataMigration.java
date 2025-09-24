package com.cuetecash.Config;

import com.cuetecash.model.Hall;
import com.cuetecash.repository.HallRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Hall Data Migration Script
 * This script will:
 * 1. Remove "Begum Rokeya Hall" and "Sheikh Hasina Hall"
 * 2. Add new halls as specified
 * 
 * Run this ONCE after updating DataInitializer.java
 * You can disable this component after migration is complete
 */
@Component
@Order(2) // Run after DataInitializer (which has default order)
public class HallDataMigration implements CommandLineRunner {

    @Autowired
    private HallRepository hallRepository;

    // Set this to false after migration is complete to disable this script
    private static final boolean MIGRATION_ENABLED = false;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (!MIGRATION_ENABLED) {
            System.out.println("Hall migration is disabled. Skipping...");
            return;
        }

        System.out.println("Starting Hall Data Migration...");

        // Step 1: Skip removing halls - just add missing ones
        // removeOldHalls();

        // Step 2: Add missing halls
        addNewHalls();

        System.out.println("Hall Data Migration completed successfully!");
        System.out.println("IMPORTANT: Set MIGRATION_ENABLED = false to disable this migration script.");
    }

    private void removeOldHalls() {
        System.out.println("Removing old halls...");

        // Find and remove "Begum Rokeya Hall"
        List<Hall> rokeya = hallRepository.findAll().stream()
                .filter(hall -> hall.getHallName().equalsIgnoreCase("Begum Rokeya Hall"))
                .toList();
        
        if (!rokeya.isEmpty()) {
            hallRepository.deleteAll(rokeya);
            System.out.println("✓ Removed: Begum Rokeya Hall");
        } else {
            System.out.println("! Begum Rokeya Hall not found (may already be removed)");
        }

        // Find and remove "Sheikh Hasina Hall"
        List<Hall> hasina = hallRepository.findAll().stream()
                .filter(hall -> hall.getHallName().equalsIgnoreCase("Sheikh Hasina Hall"))
                .toList();
        
        if (!hasina.isEmpty()) {
            hallRepository.deleteAll(hasina);
            System.out.println("✓ Removed: Sheikh Hasina Hall");
        } else {
            System.out.println("! Sheikh Hasina Hall not found (may already be removed)");
        }
    }

    private void addNewHalls() {
        System.out.println("Adding new halls...");

        // New halls to add (all 8 halls)
        String[][] newHalls = {
            {"Dr. Qudrat-e-Khuda Hall", "200"},
            {"Shahid Tareq Hall", "180"},
            {"Kazi Nazrul Islam Hall", "150"},
            {"Moktijudda Hall", "300"},
            {"Shahid Abu Sayed Hall", "250"},
            {"Sofia Kamal Hall", "220"},
            {"Shahid Mohammad Shah Hall", "280"},
            {"Begum Shamsun Nahar Hall", "300"}
        };

        for (String[] hallData : newHalls) {
            String hallName = hallData[0];
            int capacity = Integer.parseInt(hallData[1]);

            // Check if hall already exists
            boolean exists = hallRepository.findAll().stream()
                    .anyMatch(hall -> hall.getHallName().equalsIgnoreCase(hallName));

            if (!exists) {
                Hall newHall = createHall(hallName, capacity);
                hallRepository.save(newHall);
                System.out.println("✓ Added: " + hallName + " (Capacity: " + capacity + ")");
            } else {
                System.out.println("! " + hallName + " already exists (skipping)");
            }
        }
    }

    private Hall createHall(String name, int capacity) {
        Hall hall = new Hall();
        hall.setHallName(name);
        hall.setCapacity(capacity);
        return hall;
    }
}