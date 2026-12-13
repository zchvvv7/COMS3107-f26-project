import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.Rating;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

class GetNeighborhoodReportTest {

    // ------------------------------------------------------------------
    // Input validation
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportNullNeighborhoodThrowsIllegalArgumentException() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.emptyList();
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
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        assertThrows(IllegalArgumentException.class, () -> p.getNeighborhoodReport(null));
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportEmptyNeighborhoodThrowsIllegalArgumentException() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.emptyList();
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
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        assertThrows(IllegalArgumentException.class, () -> p.getNeighborhoodReport("   "));
    }

    // ------------------------------------------------------------------
    // No restaurants
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportUnknownNeighborhoodReturnsEmpty() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "2"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        Optional<NeighborhoodReport> result = p.getNeighborhoodReport("Nowhere");

        assertTrue(result.isEmpty());
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportNeighborhoodWithNoRestaurantsReturnsEmpty() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "2"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        Optional<NeighborhoodReport> result = p.getNeighborhoodReport("Chelsea");

        assertTrue(result.isEmpty()); // UI will display "No restaurants found" when it receives an empty result
    }

    // ------------------------------------------------------------------
    // Normal reports
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportValidNeighborhoodComputesCountAndAverages() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "1"),
                        new Rating("TWO", "10030", "Pizza", "5.0", "3"),
                        new Rating("OUTSIDE", "10001", "Thai", "1.0", "4"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("TWO", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "20", "A", "2025-01-01"),
                        new Inspection("OUTSIDE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "99", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem").get();

        assertEquals("Harlem", report.neighborhood);
        assertEquals(2, report.numRestaurants);
        assertEquals(4.5, report.avgRating, 0.0001);           // (4 + 5) / 2
        assertEquals(15.0, report.avgInspectionScore, 0.0001); // (10 + 20) / 2
        assertEquals(2.0, report.avgPriceLevel, 0.0001);       // (1 + 3) / 2
        assertEquals(Set.of("Pizza"), report.mostCommonCuisines);
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportDifferentCaseIsCaseInsensitive() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "2"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        NeighborhoodReport result = p.getNeighborhoodReport("hARLEM").get();
        NeighborhoodReport expected = p.getNeighborhoodReport("harlem").get();

        assertEquals(1, result.numRestaurants);
        assertEquals(expected.numRestaurants, result.numRestaurants);
        assertEquals(expected.avgRating, result.avgRating, 0.0001);
        assertEquals(expected.avgInspectionScore, result.avgInspectionScore, 0.0001);
        assertEquals(expected.avgPriceLevel, result.avgPriceLevel, 0.0001);
        assertEquals(expected.mostCommonCuisines, result.mostCommonCuisines);
    }

    // ------------------------------------------------------------------
    // Most common cuisine
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportOneCuisineMostCommonReturnsOnlyThatCuisine() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Thai", "4.0", "2"),
                        new Rating("TWO", "10027", "Pizza", "4.0", "2"),
                        new Rating("THREE", "10027", "Thai", "4.0", "2"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("TWO", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("THREE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem").get();

        assertEquals(Set.of("Thai"), report.mostCommonCuisines);
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportTiedCuisinesReturnsAllTied() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                // Pizza and Thai are both popular with 2 reports
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "2"),
                        new Rating("TWO", "10027", "Thai", "4.0", "2"),
                        new Rating("THREE", "10027", "Pizza", "4.0", "2"),
                        new Rating("FOUR", "10027", "Thai", "4.0", "2"),
                        new Rating("FIVE", "10027", "Cafe", "4.0", "2"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("TWO", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("THREE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("FOUR", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("FIVE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem").get();

        assertEquals(Set.of("Pizza", "Thai"), report.mostCommonCuisines);
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportBlankCuisineIsNotCounted() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", " ", "4.0", "2"),
                        new Rating("TWO", "10027", " ", "4.0", "2"),
                        new Rating("THREE", "10027", "Pizza", "4.0", "2"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("TWO", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("THREE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem").get();

        assertEquals(3, report.numRestaurants);
        assertEquals(Set.of("Pizza"), report.mostCommonCuisines);
    }

    // ------------------------------------------------------------------
    // Malformed values (e.g. rows RatingReader splits wrong)
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportMalformedRatingAndPriceSkippedFromThoseAverages() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "1"),
                        new Rating("TWO", "10027", "Pizza", "5.0", "3"),
                        new Rating("JUICE", "10027", "\"Juice", " Smoothies", " Fruit Salads\""));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("TWO", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "20", "A", "2025-01-01"),
                        new Inspection("JUICE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "30", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem").get();

        assertEquals(3, report.numRestaurants);
        assertEquals(4.5, report.avgRating, 0.0001);           // (4 + 5) / 2
        assertEquals(2.0, report.avgPriceLevel, 0.0001);       // (1 + 3) / 2
        assertEquals(20.0, report.avgInspectionScore, 0.0001); // (10 + 20 + 30) / 3
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportRestaurantWithoutInspectionSkippedFromScoreAverage() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "1"),
                        new Rating("TWO", "10027", "Pizza", "5.0", "3"),
                        new Rating("NO INSPECTION", "10027", "Pizza", "3.0", "2"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("TWO", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "20", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem").get();

        assertEquals(3, report.numRestaurants);
        assertEquals(15.0, report.avgInspectionScore, 0.0001); // (10 + 20) / 2
        assertEquals(4.0, report.avgRating, 0.0001);           // (4 + 5 + 3) / 3
    }

    // ------------------------------------------------------------------
    // Nothing to average
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportNoInspectionScoresThrowsIllegalStateException() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "2"),
                        new Rating("TWO", "10027", "Thai", "5.0", "3"));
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
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        assertThrows(IllegalStateException.class, () -> p.getNeighborhoodReport("Harlem"));
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportNoValidRatingsOrPricesThrowsIllegalStateException() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("JUICE", "10027", "\"Juice", " Smoothies", " Fruit Salads\""));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("JUICE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        assertThrows(IllegalStateException.class, () -> p.getNeighborhoodReport("Harlem"));
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportNullCuisineIsNotCounted() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", null, "4.0", "2"),
                        new Rating("TWO", "10027", "Pizza", "4.0", "2"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("TWO", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem").get();

        assertEquals(2, report.numRestaurants);
        assertEquals(Set.of("Pizza"), report.mostCommonCuisines);
    }

    @org.junit.jupiter.api.Test
    void testNeighborhoodReportNoValidPricesThrowsIllegalStateException() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "abc"),
                        new Rating("TWO", "10027", "Thai", "5.0", "not a price"));
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ONE", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "10", "A", "2025-01-01"),
                        new Inspection("TWO", "MANHATTAN", "BROADWAY", "10027", "some violation", "Y", "20", "A", "2025-01-01"));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        RestaurantProcessor p = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);

        assertThrows(IllegalStateException.class, () -> p.getNeighborhoodReport("Harlem"));
    }
}
