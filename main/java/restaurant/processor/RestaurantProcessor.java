package restaurant.processor;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;

import java.util.*;


public class RestaurantProcessor {

    protected final List<Rating> ratings;
    protected final List<Inspection> inspections;
    protected final List<ZipCode> zipCodes;

    public RestaurantProcessor(RatingReader ratingReader,
                               InspectionReader inspectionReader,
                               ZipCodeReader zipCodeReader) {
        Objects.requireNonNull(ratingReader, "ratingReader must not be null");
        Objects.requireNonNull(inspectionReader, "inspectionReader must not be null");
        Objects.requireNonNull(zipCodeReader, "zipCodeReader must not be null");

        // Load each file once; unmodifiable so callers can't change our data.
        this.ratings = Collections.unmodifiableList(ratingReader.readRatings());
        this.inspections = Collections.unmodifiableList(inspectionReader.readInspections());
        this.zipCodes = Collections.unmodifiableList(zipCodeReader.readZipCodes());
    }


    public Optional<Inspection> getInspectionForRestaurant(String dba) {
        requireNonBlank(dba, "Restaurant name");
        for (Inspection inspection : inspections) {
            if (sameText(inspection.restaurant, dba)) {
                return Optional.of(inspection);
            }
        }
        return Optional.empty();
    }


    public Optional<RestaurantSummary> getRestaurantInfo(String selection) {
        requireNonBlank(selection, "Restaurant name");
        for (Rating rating : ratings) {
            if (sameText(rating.restaurant, selection)) {
                return Optional.of(buildSummary(rating));
            }
        }
        return Optional.empty();
    }


    public List<RestaurantSummary> getRestaurantsInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        Set<String> zipsInNeighborhood = new HashSet<>();
        for (ZipCode z : zipCodes) {
            // System.out.println(z.neighborhood);
            if (sameText(z.neighborhood, neighborhood)) {
                zipsInNeighborhood.add(z.zip.trim());
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (Rating r : ratings) {
            if (r.zip != null && zipsInNeighborhood.contains(r.zip.trim())) {
                results.add(buildSummary(r));
            }
        }

        results.sort((a, b) -> a.restaurant.compareToIgnoreCase(b.restaurant));
        return results;
    }

    // Feature 1: Search by Neighborhood and Cuisine
    public List<RestaurantSummary> getRestaurantsByNeighborhoodAndCuisine(String neighborhood, String cuisine) {
        requireNonBlank(cuisine, "Cuisine");
        List<RestaurantSummary> results = new ArrayList<>();
        for (RestaurantSummary restaurant : getRestaurantsInNeighborhood(neighborhood)) {
            if (sameText(restaurant.cuisine, cuisine)) {
                results.add(restaurant);
            }
        }
        return results;
    }

    // Feature 2: Best Restaurants by Cuisine in Neighborhood
    public List<RestaurantSummary> getBestRestaurantsByCuisineInNeighborhood(String neighborhood) {
        Map<String, Double> highest = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        Map<String, List<RestaurantSummary>> best = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (RestaurantSummary restaurant : getRestaurantsInNeighborhood(neighborhood)) {
            if (restaurant.cuisine == null || restaurant.cuisine.isBlank() || restaurant.rating == null) {
                continue;
            }
            double rating;
            try {
                rating = Double.parseDouble(restaurant.rating.trim());
            } catch (NumberFormatException e) {
                // skip malformed rating
                continue;
            }
            if (!(rating >= 0 && rating <= 5)) {
                continue;
            }

            String cuisine = restaurant.cuisine.trim();
            double previous = highest.getOrDefault(cuisine, Double.NEGATIVE_INFINITY);
            if (rating > previous) {
                highest.put(cuisine, rating);
                best.put(cuisine, new ArrayList<>());
            }
            if (rating >= previous) {
                best.get(cuisine).add(restaurant);
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (List<RestaurantSummary> winners : best.values()) {
            results.addAll(winners);
        }
        return results;
    }

    //Feature 3: Neighborhood Report
    public Optional<NeighborhoodReport> getNeighborhoodReport(String neighborhood) {
        if (neighborhood == null) {
            throw new IllegalArgumentException("Neighborhood must not be null.");
        }
        List<RestaurantSummary> restaurants = getRestaurantsInNeighborhood(neighborhood);
        if (restaurants.isEmpty()) {
            return Optional.empty();
        }

        int count = restaurants.size();

        double ratingSum = 0, scoreSum = 0, priceSum = 0;
        int ratingCount = 0, scoreCount = 0, priceCount = 0;
        Map<String, Integer> cuisineCounts = new HashMap<>();
        int maxCount = 0;
        for (RestaurantSummary s : restaurants) {
            // Malformed values (e.g. a row RatingReader split wrong, or "N/A" when a
            // restaurant has no inspection) are skipped instead of crashing the report.
            try {
                ratingSum += Double.parseDouble(s.rating.trim());
                ratingCount++;
            } catch (NumberFormatException e) {
                // skip malformed rating
            }
            try {
                scoreSum += Double.parseDouble(s.inspectionScore.trim());
                scoreCount++;
            } catch (NumberFormatException e) {
                // skip missing or malformed inspection score
            }
            try {
                priceSum += Double.parseDouble(s.priceLevel.trim());
                priceCount++;
            } catch (NumberFormatException e) {
                // skip malformed price level
            }
            if (s.cuisine != null && !s.cuisine.isBlank()) {
                String cuisine = s.cuisine.trim();
                int newCount = cuisineCounts.getOrDefault(cuisine, 0) + 1;
                cuisineCounts.put(cuisine, newCount);
                if (newCount > maxCount) {
                    maxCount = newCount;
                }
            }
        }
        if (ratingCount == 0 || scoreCount == 0 || priceCount == 0) {
            throw new IllegalStateException("No numeric values to average.");
        }
        double avgRating = ratingSum / ratingCount;
        double avgScore = scoreSum / scoreCount;
        double avgPrice = priceSum / priceCount;

        // Most common cuisine(s): keep every cuisine tied for the highest count
        Set<String> topCuisines = new HashSet<>();
        for (Map.Entry<String, Integer> entry : cuisineCounts.entrySet()) {
            if (entry.getValue() == maxCount) {
                topCuisines.add(entry.getKey());
            }
        }

        return Optional.of(new NeighborhoodReport(
                neighborhood.trim(), count, avgRating, avgScore, avgPrice, topCuisines));
    }

    // Feature 4: Restaurants by Price level
    public List<RestaurantSummary> getRestaurantsByPriceLevel(String neighborhood, int price) {
        if (neighborhood == null) {
            throw new IllegalArgumentException("Neighborhood must not be null.");
        }
        if (price < 1 || price > 4) {
            throw new IllegalArgumentException("Price level must be between 1 and 4.");
        }
        List<RestaurantSummary> results = new ArrayList<>();
        for (RestaurantSummary r : getRestaurantsInNeighborhood(neighborhood)) {
            try {
                if (Integer.parseInt(r.priceLevel.trim()) <= price) {
                    results.add(r);
                }
            } catch (NumberFormatException e) {
                // skip malformed price level
            }
        }
        // sort highest price first
        results.sort((r1, r2) -> Integer.compare(
                Integer.parseInt(r2.priceLevel.trim()), Integer.parseInt(r1.priceLevel.trim())));
        return results;
    }

    // Feature 5: Top N Restaurants by Inspection Grade and Rating
    public List<RestaurantSummary> getTopNRestaurants(String neighborhood, double minimumRating, String minimumGrade, int n) {
        requireNonBlank(neighborhood, "Neighborhood");
        if (!(minimumRating >= 0.0 && minimumRating <= 5.0)) {
            throw new IllegalArgumentException("Minimum rating must be between 0 and 5.");
        }
        requireNonBlank(minimumGrade, "Inspection grade");
        String normalizedGrade = minimumGrade.trim().toUpperCase();
        int minimumGradeRank;

        if (normalizedGrade.equals("A")) {
            minimumGradeRank = 3;
        } else if (normalizedGrade.equals("B")) {
            minimumGradeRank = 2;
        } else if (normalizedGrade.equals("C")) {
            minimumGradeRank = 1;
        } else {
            throw new IllegalArgumentException("Inspection grade must be A, B, or C.");
        }

        if (n <= 0) {
            throw new IllegalArgumentException("Number of restaurants must be positive.");
        }

        List<RestaurantSummary> restaurants = getRestaurantsInNeighborhood(neighborhood);
        List<RestaurantSummary> results = new ArrayList<>();

        for (RestaurantSummary restaurant : restaurants) {
            if (restaurant.rating == null) {
                continue;
            }
            double reviewRating;
            try {
                reviewRating = Double.parseDouble(restaurant.rating.trim());
            } catch (NumberFormatException e) {
                continue;
            }
            if (!Double.isFinite(reviewRating)) {
                continue;
            }
            int restaurantGradeRank;

            if (sameText(restaurant.inspectionGrade, "A")) {
                restaurantGradeRank = 3;
            } else if (sameText(restaurant.inspectionGrade, "B")) {
                restaurantGradeRank = 2;
            } else if (sameText(restaurant.inspectionGrade, "C")) {
                restaurantGradeRank = 1;
            } else {
                continue;
            }

            if (reviewRating >= minimumRating && restaurantGradeRank >= minimumGradeRank) {
                results.add(restaurant);
                if (results.size() == n) {
                    break;
                }
            }
        }
        return results;
    }

    // Feature 6: Restaurants by Cuisine
    public Map<String, List<RestaurantSummary>> getRestaurantsByCuisine(String cuisine) {
        requireNonBlank(cuisine, "Cuisine");
        Map<String, String> neighborhoodByZip = new HashMap<>();

        for (ZipCode zipCode : zipCodes) {
            if (zipCode.zip != null && zipCode.neighborhood != null && !zipCode.neighborhood.isBlank()) {
                neighborhoodByZip.put(zipCode.zip.trim(), zipCode.neighborhood.trim());
            }
        }

        Map<String, List<RestaurantSummary>> results = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (Rating rating : ratings) {
            if (!sameText(rating.cuisine, cuisine) || rating.zip == null) {
                continue;
            }
            String neighborhood = neighborhoodByZip.get(rating.zip.trim());
            if (neighborhood == null) {
                continue;
            }
            results.computeIfAbsent(neighborhood, key -> new ArrayList<>()).add(buildSummary(rating));
        }
        for (List<RestaurantSummary> restaurants : results.values()) {
            restaurants.sort((a, b) -> a.restaurant.compareToIgnoreCase(b.restaurant));
        }
        return results;
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Joins a rating with its inspection (matched by restaurant name). */
    RestaurantSummary buildSummary(Rating r) {
        Optional<Inspection> inspection = Optional.empty();//findInspection(r.restaurant);
        for (Inspection in : inspections) {
            if (sameText(in.restaurant, r.restaurant)) {
                inspection = Optional.of(in);
                break;
            }
        }

        // A restaurant in ratings.csv might still be missing from inspections.csv.
        String street = inspection.map(i -> i.street).orElse("N/A");
        String grade = inspection.map(i -> i.grade).orElse("N/A");
        String score = inspection.map(i -> i.score).orElse("N/A");

        return new RestaurantSummary(
                r.restaurant, street, r.zip, r.cuisine, r.rating, r.priceLevel, grade, score);
    }

    static boolean sameText(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private static void requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be empty.");
        }
    }
}
