import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

class GetRestaurantsByPriceLevelTest {

    // ------------------------------------------------------------------
    // Input validation
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testNullNeighborhoodThrowsIllegalArgumentException() {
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

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel(null, 2));
    }

    @org.junit.jupiter.api.Test
    void testEmptyNeighborhoodThrowsIllegalArgumentException() {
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

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel("   ", 2));
    }

    @org.junit.jupiter.api.Test
    void testPriceBelowOneThrowsIllegalArgumentException() {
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

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel("Harlem", 0));
    }

    @org.junit.jupiter.api.Test
    void testPriceAboveFourThrowsIllegalArgumentException() {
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

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel("Harlem", 5));
    }

    // ------------------------------------------------------------------
    // No results
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testUnknownNeighborhoodReturnsEmpty() {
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("Nowhere", 4);

        assertTrue(result.isEmpty());
    }

    @org.junit.jupiter.api.Test
    void testNoRestaurantsAtOrBelowPriceReturnsEmpty() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "3"),
                        new Rating("TWO", "10027", "Thai", "4.0", "4"));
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("Harlem", 2);

        assertTrue(result.isEmpty());
    }

    // ------------------------------------------------------------------
    // Filtering
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testExcludesRestaurantsAbovePrice() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "1"),
                        new Rating("TWO", "10027", "Thai", "4.0", "2"),
                        new Rating("THREE", "10027", "Cafe", "4.0", "3"),
                        new Rating("FOUR", "10027", "Sushi", "4.0", "4"));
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("Harlem", 2);

        assertEquals(2, result.size());
        assertEquals("TWO", result.get(0).restaurant);
        assertEquals("ONE", result.get(1).restaurant);
    }

    @org.junit.jupiter.api.Test
    void testIncludesRestaurantsEqualToPrice() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "3"));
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("Harlem", 3);

        assertEquals(1, result.size());
        assertEquals("ONE", result.get(0).restaurant);
    }

    @org.junit.jupiter.api.Test
    void testSamePriceKeepsAllRestaurants() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "2"),
                        new Rating("TWO", "10027", "Thai", "4.0", "2"),
                        new Rating("THREE", "10027", "Cafe", "4.0", "2"));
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("Harlem", 2);

        assertEquals(3, result.size());
    }

    @org.junit.jupiter.api.Test
    void testExcludesRestaurantsOutsideNeighborhood() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("INSIDE", "10030", "Pizza", "4.0", "1"),
                        new Rating("OUTSIDE", "10001", "Thai", "4.0", "1"));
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("Harlem", 4);

        assertEquals(1, result.size());
        assertEquals("INSIDE", result.get(0).restaurant);
    }

    @org.junit.jupiter.api.Test
    void testDifferentCaseIsCaseInsensitive() {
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("hARLEM", 2);

        assertEquals(1, result.size());
        assertEquals("ONE", result.get(0).restaurant);
    }

    // ------------------------------------------------------------------
    // Sorting
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testSortedHighestPriceFirst() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("A", "10027", "Pizza", "4.0", "2"),
                        new Rating("B", "10027", "Thai", "4.0", "4"),
                        new Rating("C", "10027", "Cafe", "4.0", "1"),
                        new Rating("D", "10027", "Sushi", "4.0", "3"));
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("Harlem", 4);

        assertEquals(4, result.size());
        assertEquals("4", result.get(0).priceLevel);
        assertEquals("3", result.get(1).priceLevel);
        assertEquals("2", result.get(2).priceLevel);
        assertEquals("1", result.get(3).priceLevel);
    }

    // ------------------------------------------------------------------
    // Malformed values (e.g. rows RatingReader splits wrong)
    // ------------------------------------------------------------------

    @org.junit.jupiter.api.Test
    void testMalformedPriceIsSkipped() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ONE", "10027", "Pizza", "4.0", "2"),
                        new Rating("JUICE", "10027", "\"Juice", " Smoothies", " Fruit Salads\""));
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

        List<RestaurantSummary> result = p.getRestaurantsByPriceLevel("Harlem", 4);

        assertEquals(1, result.size());
        assertEquals("ONE", result.get(0).restaurant);
    }
}
