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

class GetBestRestaurantsByCuisineInNeighborhoodTest {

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
                return Collections.emptyList();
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
            new Rating("Alpha", "10027", "Pizza", "4.0", "2"),
            new Rating("Bravo", "10030", "Pizza", "4.5", "1"),
            new Rating("Charlie", "10027", "Pizza", "3.9", "3"),
            new Rating("Delta", "10027", "Thai", "3.8", "2"),
            new Rating("Outside", "10001", "Pizza", "5.0", "1"));

    @Test
    void testHighestRatingPerCuisine() {
        List<RestaurantSummary> results = processor.getBestRestaurantsByCuisineInNeighborhood("Harlem");
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(r -> r.restaurant.equals("Bravo") && r.cuisine.equals("Pizza")));
        assertTrue(results.stream().anyMatch(r -> r.restaurant.equals("Delta") && r.cuisine.equals("Thai")));
    }

    @Test
    void testAllTiedWinners() {
        RestaurantProcessor tied = processor(
                new Rating("A", "10027", "Pizza", "4.5", "1"),
                new Rating("B", "10030", "Pizza", "4.50", "2"),
                new Rating("C", "10027", "Pizza", "4.5", "3"));
        List<RestaurantSummary> results = tied.getBestRestaurantsByCuisineInNeighborhood("Harlem");
        assertEquals(3, results.size());
        assertTrue(results.stream().anyMatch(r -> r.restaurant.equals("A")));
        assertTrue(results.stream().anyMatch(r -> r.restaurant.equals("B")));
        assertTrue(results.stream().anyMatch(r -> r.restaurant.equals("C")));
    }

    @Test
    void testHigherRatingReplacesEarlierTie() {
        RestaurantProcessor tied = processor(
                new Rating("A", "10027", "Pizza", "4.0", "1"),
                new Rating("B", "10030", "Pizza", "4.0", "2"),
                new Rating("C", "10027", "Pizza", "4.5", "3"));
        List<RestaurantSummary> results = tied.getBestRestaurantsByCuisineInNeighborhood("Harlem");
        assertEquals(1, results.size());
        assertEquals("C", results.get(0).restaurant);
    }

    @Test
    void testCaseAndWhitespace() {
        RestaurantProcessor mixed = processor(
                new Rating("A", "10027", " Pizza ", "4.0", "1"),
                new Rating("B", "10030", "PIZZA", "4.5", "2"));
        List<RestaurantSummary> results = mixed.getBestRestaurantsByCuisineInNeighborhood(" hARlem ");
        assertEquals(1, results.size());
        assertEquals("B", results.get(0).restaurant);
    }

    @Test
    void testZeroRating() {
        RestaurantProcessor zero = processor(new Rating("Cafe", "10027", "Thai", "0", "2"));
        List<RestaurantSummary> results = zero.getBestRestaurantsByCuisineInNeighborhood("Harlem");
        assertEquals(1, results.size());
        assertEquals("Cafe", results.get(0).restaurant);
    }

    @Test
    void testMaximumRating() {
        List<RestaurantSummary> results = processor.getBestRestaurantsByCuisineInNeighborhood("Chelsea");
        assertEquals(1, results.size());
        assertEquals("Outside", results.get(0).restaurant);
        assertEquals("5.0", results.get(0).rating);
    }

    @Test
    void testMalformedRatingDoesNotHideValidResult() {
        RestaurantProcessor mixed = processor(
                new Rating("Bad", "10027", "Thai", "N/A", "1"),
                new Rating("Good", "10027", "Thai", "4.2", "2"));
        List<RestaurantSummary> results = mixed.getBestRestaurantsByCuisineInNeighborhood("Harlem");
        assertEquals(1, results.size());
        assertEquals("Good", results.get(0).restaurant);
    }

    @Test
    void testSkipsNullCuisine() {
        RestaurantProcessor invalid = processor(new Rating("Cafe", "10027", null, "4", "1"));
        assertTrue(invalid.getBestRestaurantsByCuisineInNeighborhood("Harlem").isEmpty());
    }

    @Test
    void testSkipsBlankCuisine() {
        RestaurantProcessor invalid = processor(new Rating("Cafe", "10027", " ", "4", "1"));
        assertTrue(invalid.getBestRestaurantsByCuisineInNeighborhood("Harlem").isEmpty());
    }

    @Test
    void testSkipsNullRating() {
        RestaurantProcessor invalid = processor(new Rating("Cafe", "10027", "Thai", null, "1"));
        assertTrue(invalid.getBestRestaurantsByCuisineInNeighborhood("Harlem").isEmpty());
    }

    @Test
    void testSkipsNegativeRating() {
        RestaurantProcessor invalid = processor(new Rating("Cafe", "10027", "Thai", "-1", "1"));
        assertTrue(invalid.getBestRestaurantsByCuisineInNeighborhood("Harlem").isEmpty());
    }

    @Test
    void testSkipsRatingAboveFive() {
        RestaurantProcessor invalid = processor(new Rating("Cafe", "10027", "Thai", "6", "1"));
        assertTrue(invalid.getBestRestaurantsByCuisineInNeighborhood("Harlem").isEmpty());
    }

    @Test
    void testSkipsNaNRating() {
        RestaurantProcessor invalid = processor(new Rating("Cafe", "10027", "Thai", "NaN", "1"));
        assertTrue(invalid.getBestRestaurantsByCuisineInNeighborhood("Harlem").isEmpty());
    }

    @Test
    void testUnknownNeighborhood() {
        assertTrue(processor.getBestRestaurantsByCuisineInNeighborhood("Unknown").isEmpty());
    }

    @Test
    void testNullNeighborhood() {
        assertThrows(IllegalArgumentException.class, () -> processor.getBestRestaurantsByCuisineInNeighborhood(null));
    }

    @Test
    void testBlankNeighborhood() {
        assertThrows(IllegalArgumentException.class, () -> processor.getBestRestaurantsByCuisineInNeighborhood(" "));
    }
}
