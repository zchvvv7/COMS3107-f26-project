import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

class GetRestaurantsByCuisineTest {

    private static Rating rating(String name, String zip, String cuisine) {
        return new Rating(name, zip, cuisine, "4.5", "2");
    }

    private static Inspection inspection(String name) {
        return new Inspection(name, "MANHATTAN", "TEST STREET", "10027", "Test violation", "Critical", "10", "A", "2026-01-01");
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
    void getRestaurantsByCuisine_groupsAndSortsResults() {
        RestaurantProcessor processor = processor(
                Arrays.asList(
                        rating("ZEBRA PIZZA", "10001", "Pizza"),
                        rating("APPLE PIZZA", "10001", "Pizza"),
                        rating("MANGO PIZZA", "10027", "Pizza"),
                        rating("OTHER FOOD", "10027", "Thai")),
                Arrays.asList(
                        inspection("ZEBRA PIZZA"),
                        inspection("APPLE PIZZA"),
                        inspection("MANGO PIZZA"),
                        inspection("OTHER FOOD")),
                Arrays.asList(
                        zip("Zulu Neighborhood", "10001"),
                        zip("Alpha Neighborhood", "10027")));
        Map<String, List<RestaurantSummary>> results = processor.getRestaurantsByCuisine("Pizza");
        assertEquals(Arrays.asList("Alpha Neighborhood", "Zulu Neighborhood"), new ArrayList<>(results.keySet()));
        assertEquals("MANGO PIZZA", results.get("Alpha Neighborhood").get(0).restaurant);
        assertEquals("APPLE PIZZA", results.get("Zulu Neighborhood").get(0).restaurant);
        assertEquals("ZEBRA PIZZA", results.get("Zulu Neighborhood").get(1).restaurant);
    }

    @Test
    void getRestaurantsByCuisine_ignoresCaseAndWhitespace() {
        RestaurantProcessor processor = processor(
                Collections.singletonList(rating("MATCH", " 10027 ", "Pizza")),
                Collections.singletonList(inspection("MATCH")),
                Collections.singletonList(zip("Harlem", "10027 ")));
        Map<String, List<RestaurantSummary>> results = processor.getRestaurantsByCuisine("  pIzZa  ");
        assertEquals(1, results.size());
        assertEquals("MATCH", results.get("Harlem").get(0).restaurant);
    }

    @Test
    void getRestaurantsByCuisine_excludesOtherCuisines() {
        RestaurantProcessor processor = processor(
                Arrays.asList(
                        rating("PIZZA PLACE", "10027", "Pizza"),
                        rating("THAI PLACE", "10027", "Thai")),
                Arrays.asList(
                        inspection("PIZZA PLACE"),
                        inspection("THAI PLACE")),
                Collections.singletonList(zip("Harlem", "10027")));
        Map<String, List<RestaurantSummary>> results = processor.getRestaurantsByCuisine("Pizza");
        assertEquals(1, results.get("Harlem").size());
        assertEquals("PIZZA PLACE", results.get("Harlem").get(0).restaurant);
    }

    @Test
    void getRestaurantsByCuisine_unknownCuisine_returnsEmptyMap() {
        RestaurantProcessor processor = processor(
                Collections.singletonList(rating("ONE", "10027", "Pizza")),
                Collections.singletonList(inspection("ONE")),
                Collections.singletonList(zip("Harlem", "10027")));
        Map<String, List<RestaurantSummary>> results = processor.getRestaurantsByCuisine("Martian");
        assertTrue(results.isEmpty());
    }

    @Test
    void getRestaurantsByCuisine_missingZipInformation_isSkipped() {
        RestaurantProcessor processor = processor(
                Arrays.asList(
                        rating("NULL ZIP", null, "Pizza"),
                        rating("UNKNOWN ZIP", "99999", "Pizza"),
                        rating("VALID", "10027", "Pizza")),
                Collections.singletonList(inspection("VALID")),
                Arrays.asList(
                        zip("Harlem", "10027"),
                        zip(null, "10030")));
        Map<String, List<RestaurantSummary>> results = processor.getRestaurantsByCuisine("Pizza");
        assertEquals(1, results.size());
        assertEquals("VALID", results.get("Harlem").get(0).restaurant);
    }

    @Test
    void getRestaurantsByCuisine_missingInspection_usesNotAvailable() {
        RestaurantProcessor processor = processor(
                Collections.singletonList(rating("NO INSPECTION", "10027", "Pizza")),
                Collections.emptyList(),
                Collections.singletonList(zip("Harlem", "10027")));
        RestaurantSummary result = processor.getRestaurantsByCuisine("Pizza").get("Harlem").get(0);
        assertEquals("N/A", result.inspectionGrade);
        assertEquals("N/A", result.inspectionScore);
    }

    @Test
    void getRestaurantsByCuisine_nullOrBlankCuisine_throwsException() {
        RestaurantProcessor processor = processor(Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByCuisine(null));
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByCuisine("   "));
    }
}
