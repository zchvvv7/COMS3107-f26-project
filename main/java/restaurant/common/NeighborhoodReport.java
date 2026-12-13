package restaurant.common;

import java.util.Set;

public class NeighborhoodReport {

    public String neighborhood;
    public int numRestaurants;
    public double avgRating;
    public double avgInspectionScore;
    public double avgPriceLevel;
    public Set<String> mostCommonCuisines;

    public NeighborhoodReport(String neighborhood, int numRestaurants, double avgRating,
                              double avgInspectionScore, double avgPriceLevel,
                              Set<String> mostCommonCuisines) {
        this.neighborhood = neighborhood;
        this.numRestaurants = numRestaurants;
        this.avgRating = avgRating;
        this.avgInspectionScore = avgInspectionScore;
        this.avgPriceLevel = avgPriceLevel;
        this.mostCommonCuisines = mostCommonCuisines;
    }

    public NeighborhoodReport() {

    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj instanceof NeighborhoodReport == false) return false;
        NeighborhoodReport other = (NeighborhoodReport) obj;
        return other.neighborhood != null && other.neighborhood.equals(this.neighborhood)
                && other.numRestaurants == this.numRestaurants
                && other.avgRating == this.avgRating
                && other.avgInspectionScore == this.avgInspectionScore
                && other.avgPriceLevel == this.avgPriceLevel
                && other.mostCommonCuisines != null && other.mostCommonCuisines.equals(this.mostCommonCuisines);
    }

    @Override
    public int hashCode() {
        int hashcode = numRestaurants;
        if (neighborhood != null) hashcode += neighborhood.hashCode();
        hashcode += Double.hashCode(avgRating);
        hashcode += Double.hashCode(avgInspectionScore);
        hashcode += Double.hashCode(avgPriceLevel);
        if (mostCommonCuisines != null) hashcode += mostCommonCuisines.hashCode();
        return hashcode;
    }

    @Override
    public String toString() {
        return "Neighborhood report: " + neighborhood
                + "\n  Number of restaurants: " + numRestaurants
                + "\n  Average review rating: " + String.format("%.2f", avgRating)
                + "\n  Average inspection score: " + String.format("%.2f", avgInspectionScore)
                + "\n  Average price level: " + String.format("%.2f", avgPriceLevel)
                + "\n  Most common cuisine(s): " + String.join(", ", mostCommonCuisines);
    }
}
