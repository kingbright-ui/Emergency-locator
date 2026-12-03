package com.brighton.locator.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test class for the GeoUtils utility class
class GeoUtilsTest {

    // Test case to verify that the distance between the same point is zero
    @Test
    void samePointIsZeroDistance() {
        assertEquals(0.0, GeoUtils.distanceKm(-1.2921, 36.8219, -1.2921, 36.8219), 0.0001);
    }

    // Test case to verify that the distance between two points is calculated correctly
    @Test
    void oneDegreeOfLongitudeAtEquatorIsAbout111Km() {
        assertEquals(111.19, GeoUtils.distanceKm(0, 0, 0, 1), 0.1);
    }

    // Test case to verify that the distance between two points is symmetric
    @Test
    void distanceIsSymmetric() {
        double ab = GeoUtils.distanceKm(-1.3136, 36.7890, -1.2540, 36.8650); // Nairobi to Karen
        double ba = GeoUtils.distanceKm(-1.2540, 36.8650, -1.3136, 36.7890); // Karen to Nairobi
        assertEquals(ab, ba, 0.0001);
        assertTrue(ab > 0);
    }
}
