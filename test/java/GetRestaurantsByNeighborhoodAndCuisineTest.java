import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

class GetRestaurantsByNeighborhoodAndCuisineTest {

    private static RestaurantProcessor processor(Rating... ratings) {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(ratings);
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.singletonList(new Inspection("Zest", "Manhattan", "Main Street",
                        "10027", "Test violation", "Critical", "10", "A", "2026-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        return new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
    }

    private final RestaurantProcessor processor = processor(
            new Rating("Zest", "10027", "Pizza", "4.0", "2"),
            new Rating("alpha", "10030", "Pizza", "3.8", "1"),
            new Rating("Other cuisine", "10027", "Pizza Bar", "4.5", "3"),
            new Rating("Outside", "10001", "Pizza", "5.0", "3"));

    @Test
    void testSortedAcrossZipCodes() {
        List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisine("Harlem", "Pizza");
        assertEquals(2, results.size());
        assertEquals("alpha", results.get(0).restaurant);
        assertEquals("Zest", results.get(1).restaurant);
    }

    @Test
    void testExactCuisineMatch() {
        List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisine("Harlem", "Pizza Bar");
        assertEquals(1, results.size());
        assertEquals("Other cuisine", results.get(0).restaurant);
    }

    @Test
    void testOnlyRequestedNeighborhood() {
        List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisine("Chelsea", "Pizza");
        assertEquals(1, results.size());
        assertEquals("Outside", results.get(0).restaurant);
    }

    @Test
    void testCaseAndWhitespace() {
        RestaurantProcessor mixed = processor(new Rating("Cafe", "10027", " PIZZA ", "3.5", "1"));
        List<RestaurantSummary> results = mixed.getRestaurantsByNeighborhoodAndCuisine(" hARlem ", " piZza ");
        assertEquals(1, results.size());
        assertEquals("Cafe", results.get(0).restaurant);
    }

    @Test
    void testSummaryIncludesInspection() {
        RestaurantSummary result = processor.getRestaurantsByNeighborhoodAndCuisine("Harlem", "Pizza").get(1);
        assertEquals("Zest", result.restaurant);
        assertEquals("10027", result.zip);
        assertEquals("Pizza", result.cuisine);
        assertEquals("4.0", result.rating);
        assertEquals("2", result.priceLevel);
        assertEquals("Main Street", result.street);
        assertEquals("A", result.inspectionGrade);
        assertEquals("10", result.inspectionScore);
    }

    @Test
    void testNoMatchingCuisine() {
        assertTrue(processor.getRestaurantsByNeighborhoodAndCuisine("Harlem", "Thai").isEmpty());
    }

    @Test
    void testNullCuisine() {
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByNeighborhoodAndCuisine("Harlem", null));
    }

    @Test
    void testBlankCuisine() {
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByNeighborhoodAndCuisine("Harlem", " "));
    }

    @Test
    void testUnknownNeighborhood() {
        assertTrue(processor.getRestaurantsByNeighborhoodAndCuisine("Unknown", "Pizza").isEmpty());
    }

    @Test
    void testNullNeighborhood() {
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByNeighborhoodAndCuisine(null, "Pizza"));
    }

    @Test
    void testBlankNeighborhood() {
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByNeighborhoodAndCuisine(" ", "Pizza"));
    }
}
