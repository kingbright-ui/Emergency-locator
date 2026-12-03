package com.brighton.locator.config;

import com.brighton.locator.model.*;
import com.brighton.locator.repository.AreaRepository;
import com.brighton.locator.repository.ResourceRepository;
import com.brighton.locator.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Inserts demo data the first time the app runs against an empty database.
 * Coordinates are APPROXIMATE sample points: replace them with surveyed data before your demo.
 * CHANGE the default passwords below before deploying anywhere public.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final AreaRepository areas;
    private final ResourceRepository resources;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, AreaRepository areas,
                      ResourceRepository resources, PasswordEncoder encoder) {
        this.users = users;
        this.areas = areas;
        this.resources = resources;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        Map<String, Area> byName = new HashMap<>();
        if (areas.count() == 0) {
            for (String n : new String[]{"Kibera", "Mathare", "Mukuru", "Kawangware", "Korogocho", "Nairobi CBD","Pangani"}) {
                byName.put(n, areas.save(new Area(n)));
            }
        } else {
            areas.findAll().forEach(a -> byName.put(a.getName(), a));
        }
        Area kibera = byName.get("Kibera");

        if (users.count() == 0) {
            users.save(user("System Administrator", "admin", "admin@locator.local", "Admin@123", Role.ADMIN, true, null));
            users.save(user("Demo Volunteer", "volunteer1", "volunteer1@locator.local", "Volunteer@123", Role.VOLUNTEER, true, kibera));
            users.save(user("Demo Resident", "resident1", "resident1@locator.local", "Resident@123", Role.RESIDENT, true, null));
        }

        // Databases created before area scoping: give the demo volunteer an area so they are not locked out.
        users.findByUsername("volunteer1").ifPresent(u -> {
            if (u.getRole() == Role.VOLUNTEER && u.getArea() == null && kibera != null) {
                u.setArea(kibera);
                users.save(u);
            }
        });

        if (resources.count() == 0 && kibera != null) {
            resources.save(res("(Sample) Kibera Community Hall", ResourceType.SHELTER, EmergencyType.FLOOD,
                    ResourceStatus.OPEN, -1.3136, 36.7890, "0700 000 001", 200, kibera,
                    "Sample shelter used for demonstration."));
            resources.save(res("(Sample) Mathare North Health Point", ResourceType.FIRST_AID, EmergencyType.GENERAL,
                    ResourceStatus.OPEN, -1.2540, 36.8650, "0700 000 002", 40, byName.get("Mathare"),
                    "Sample first-aid point."));
            resources.save(res("(Sample) Mukuru Social Hall", ResourceType.SHELTER, EmergencyType.FLOOD,
                    ResourceStatus.FULL, -1.3200, 36.8800, "0700 000 003", 150, byName.get("Mukuru"),
                    "Sample shelter currently at capacity."));
            resources.save(res("(Sample) Nairobi CBD Fire Post", ResourceType.FIRE_SERVICE, EmergencyType.FIRE,
                    ResourceStatus.OPEN, -1.2900, 36.8240, "0700 000 004", null, byName.get("Nairobi CBD"),
                    "Sample fire service point."));
            resources.save(res("(Sample) Kawangware Water Point", ResourceType.FOOD_WATER, EmergencyType.GENERAL,
                    ResourceStatus.OPEN, -1.2850, 36.7450, null, null, byName.get("Kawangware"),
                    "Sample water distribution point."));
            resources.save(res("(Sample) Korogocho Rescue Contact", ResourceType.RESCUE_CONTACT, EmergencyType.GENERAL,
                    ResourceStatus.OPEN, -1.2460, 36.8860, "0700 000 006", null, byName.get("Korogocho"),
                    "Sample community rescue coordinator."));
        }
    }

    private AppUser user(String fullName, String username, String email, String rawPassword,
                         Role role, boolean approved, Area area) {
        AppUser u = new AppUser();
        u.setFullName(fullName);
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(encoder.encode(rawPassword));
        u.setRole(role);
        u.setApproved(approved);
        u.setArea(area);
        return u;
    }

    private EmergencyResource res(String name, ResourceType type, EmergencyType em, ResourceStatus status,
                                  double lat, double lng, String phone, Integer capacity, Area area, String desc) {
        EmergencyResource r = new EmergencyResource();
        r.setName(name);
        r.setType(type);
        r.setEmergencyType(em);
        r.setStatus(status);
        r.setLatitude(lat);
        r.setLongitude(lng);
        r.setContactPhone(phone);
        r.setCapacity(capacity);
        r.setArea(area);
        r.setDescription(desc);
        r.setLastUpdatedBy("admin");
        return r;
    }
}
