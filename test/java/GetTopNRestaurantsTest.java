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

class GetTopNRestaurantsTest {

    private static Rating rating(String name, String zip, String reviewRating) {
        return new Rating(name, zip, "Test Cuisine", reviewRating, "2");
    }

    private static Inspection inspection(String name, String grade) {
        return new Inspection(name, "MANHATTAN", "TEST STREET", "10027", "Test violation", "Critical", "10", grade, "2026-01-01");
    }

    private static ZipCode zip(String neighborhood, String zip) {
        return new ZipCode("Manhattan", neighborhood, zip);
    }

    private static RestaurantProcessor processor(List<Rating> ratings, List<Inspection> inspections, List<ZipCode> zipCodes) {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return ratings;
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return inspections;
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return zipCodes;
            }
        };
        return new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
    }

    @Test
    void getTopNRestaurants_filtersByNeighborhoodRatingAndGrade() {
        RestaurantProcessor processor = processor(
                Arrays.asList(
                        rating("A HIGH", "10027", "4.7"),
                        rating("B EQUAL", "10027", "4.0"),
                        rating("C GRADE", "10027", "5.0"),
                        rating("A LOW", "10027", "3.9"),
                        rating("Z GRADE", "10027", "5.0"),
                        rating("OUTSIDE", "10001", "5.0")),
                Arrays.asList(
                        inspection("A HIGH", "A"),
                        inspection("B EQUAL", "B"),
                        inspection("C GRADE", "C"),
                        inspection("A LOW", "A"),
                        inspection("Z GRADE", "Z"),
                        inspection("OUTSIDE", "A")),
                Arrays.asList(
                        zip("Harlem", "10027"),
                        zip("Chelsea", "10001")));
        List<RestaurantSummary> results = processor.getTopNRestaurants("Harlem", 4.0, "B", 10);
        assertEquals(2, results.size());
        assertEquals("A HIGH", results.get(0).restaurant);
        assertEquals("B EQUAL", results.get(1).restaurant);
    }

    @Test
    void getTopNRestaurants_minimumGradeA_acceptsOnlyA() {
        RestaurantProcessor processor = processor(
                Arrays.asList(
                        rating("A RESTAURANT", "10027", "5.0"),
                        rating("B RESTAURANT", "10027", "5.0")),
                Arrays.asList(
                        inspection("A RESTAURANT", "A"),
                        inspection("B RESTAURANT", "B")),
                Collections.singletonList(zip("Harlem", "10027")));
        List<RestaurantSummary> results = processor.getTopNRestaurants("Harlem", 0.0, "A", 10);
        assertEquals(1, results.size());
        assertEquals("A RESTAURANT", results.get(0).restaurant);
    }

    @Test
    void getTopNRestaurants_minimumGradeC_acceptsAAndBAndC() {
        RestaurantProcessor processor = processor(
                Arrays.asList(
                        rating("A RESTAURANT", "10027", "5.0"),
                        rating("B RESTAURANT", "10027", "5.0"),
                        rating("C RESTAURANT", "10027", "5.0")),
                Arrays.asList(
                        inspection("A RESTAURANT", "A"),
                        inspection("B RESTAURANT", "B"),
                        inspection("C RESTAURANT", "C")),
                Collections.singletonList(zip("Harlem", "10027")));
        List<RestaurantSummary> results = processor.getTopNRestaurants("Harlem", 0.0, "C", 10);
        assertEquals(3, results.size());
    }

    @Test
    void getTopNRestaurants_returnsAtMostNRestaurants() {
        RestaurantProcessor processor = processor(
                Arrays.asList(
                        rating("ALPHA", "10027", "5.0"),
                        rating("BRAVO", "10027", "5.0"),
                        rating("CHARLIE", "10027", "5.0")),
                Arrays.asList(
                        inspection("ALPHA", "A"),
                        inspection("BRAVO", "A"),
                        inspection("CHARLIE", "A")),
                Collections.singletonList(zip("Harlem", "10027")));
        List<RestaurantSummary> results = processor.getTopNRestaurants("Harlem", 0.0, "C", 2);
        assertEquals(2, results.size());
        assertEquals("ALPHA", results.get(0).restaurant);
        assertEquals("BRAVO", results.get(1).restaurant);
    }

    @Test
    void getTopNRestaurants_ignoresCaseAndWhitespace() {
        RestaurantProcessor processor = processor(
                Collections.singletonList(
                        rating("MATCH", " 10027 ", "5.0")),
                Collections.singletonList(
                        inspection("MATCH", "A")),
                Collections.singletonList(
                        zip("Harlem", "10027 ")));
        List<RestaurantSummary> results = processor.getTopNRestaurants("  hArLeM  ", 5.0, "  a  ", 1);
        assertEquals(1, results.size());
        assertEquals("MATCH", results.get(0).restaurant);
    }

    @Test
    void getTopNRestaurants_skipsInvalidStoredRatingsAndGrades() {
        RestaurantProcessor processor = processor(
                Arrays.asList(
                        rating("MALFORMED RATING", "10027", "not-a-number"),
                        rating("NAN RATING", "10027", "NaN"),
                        rating("NO INSPECTION", "10027", "5.0"),
                        rating("NULL RATING", "10027", null),
                        rating("VALID", "10027", "5.0"),
                        rating("Z GRADE", "10027", "5.0")),
                Arrays.asList(
                        inspection("MALFORMED RATING", "A"),
                        inspection("NAN RATING", "A"),
                        inspection("NULL RATING", "A"),
                        inspection("VALID", "A"),
                        inspection("Z GRADE", "Z")),
                Collections.singletonList(zip("Harlem", "10027")));
        List<RestaurantSummary> results = processor.getTopNRestaurants("Harlem", 0.0, "A", 10);
        assertEquals(1, results.size());
        assertEquals("VALID", results.get(0).restaurant);
    }

    @Test
    void getTopNRestaurants_unknownNeighborhood_returnsEmptyList() {
        RestaurantProcessor processor = processor(
                Collections.singletonList(
                        rating("ONE", "10027", "5.0")),
                Collections.singletonList(
                        inspection("ONE", "A")),
                Collections.singletonList(
                        zip("Harlem", "10027")));
        List<RestaurantSummary> results = processor.getTopNRestaurants("Atlantis", 0.0, "A", 5);
        assertTrue(results.isEmpty());
    }

    @Test
    void getTopNRestaurants_nullOrBlankNeighborhood_throwsException() {
        RestaurantProcessor processor = emptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants(null, 4.0, "A", 1));
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("   ", 4.0, "A", 1));
    }

    @Test
    void getTopNRestaurants_ratingOutsideRangeOrNaN_throwsException() {
        RestaurantProcessor processor = emptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("Harlem", -0.1, "A", 1));
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("Harlem", 5.1, "A", 1));
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("Harlem", Double.NaN, "A", 1));
    }

    @Test
    void getTopNRestaurants_invalidGrade_throwsException() {
        RestaurantProcessor processor = emptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("Harlem", 4.0, null, 1));
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("Harlem", 4.0, "   ", 1));
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("Harlem", 4.0, "D", 1));
    }

    @Test
    void getTopNRestaurants_nonPositiveN_throwsException() {
        RestaurantProcessor processor = emptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("Harlem", 4.0, "A", 0));
        assertThrows(IllegalArgumentException.class, () -> processor.getTopNRestaurants("Harlem", 4.0, "A", -1));
    }

    private static RestaurantProcessor emptyProcessor() {
        return processor(Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
    }
}
