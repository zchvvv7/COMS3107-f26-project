package restaurant.ui;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.RestaurantSummary;
import restaurant.processor.RestaurantProcessor;

public class UI {
    private RestaurantProcessor processor;

    public UI(RestaurantProcessor rp){
        this.processor = rp;
    }

    public void doInspectionForRestaurant(Scanner scanner) {
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("No data found");
            return;
        }
        Optional<Inspection> inspection = processor.getInspectionForRestaurant(name);
        if (inspection.isPresent()) {
            System.out.println(inspection.get());
        } else {
            System.out.println("No data found");
        }
    }

    public void doRestaurantInfo(Scanner scanner) {
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("No data found");
            return;
        }
        Optional<RestaurantSummary> summary = processor.getRestaurantInfo(name);
        if (summary.isPresent()) {
            System.out.println(summary.get());
        } else {
            System.out.println("No data found");
        }
    }

    public void doRestaurantsInNeighborhood(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("No data found");
            return;
        }
        List<RestaurantSummary> list = processor.getRestaurantsInNeighborhood(name);
        if (list.isEmpty()) {
            System.out.println("No data found");
        } else {
            list.forEach(r -> System.out.println(r));
        }
    }

    public void doRestaurantsByNeighborhoodAndCuisine(Scanner scanner) {
        System.out.println("Enter a neighborhood name:");
        String neighborhood = scanner.nextLine().trim();
        if (neighborhood.isBlank()) {
            System.out.println("No restaurants found");
            return;
        }
        System.out.println("Enter a cuisine type:");
        String cuisine = scanner.nextLine().trim();
        if (cuisine.isBlank()) {
            System.out.println("No restaurants found");
            return;
        }
        List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisine(neighborhood, cuisine);
        if (results.isEmpty()) {
            System.out.println("No restaurants found");
        } else {
            results.forEach(System.out::println);
        }
    }

    public void doBestRestaurantsByCuisineInNeighborhood(Scanner scanner) {
        System.out.println("Enter a neighborhood name:");
        String neighborhood = scanner.nextLine().trim();
        if (neighborhood.isBlank()) {
            System.out.println("No restaurants found");
            return;
        }
        List<RestaurantSummary> results = processor.getBestRestaurantsByCuisineInNeighborhood(neighborhood);
        if (results.isEmpty()) {
            System.out.println("No restaurants found");
        } else {
            results.forEach(System.out::println);
        }
    }

    public void doNeighborhoodReport(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("No restaurants found");
            return;
        }
        Optional<NeighborhoodReport> result;
        try {
            result = processor.getNeighborhoodReport(name);
        } catch (IllegalStateException e) {
            System.out.println("No data found");
            return;
        }
        if (result.isEmpty()) {
            System.out.println("No restaurants found");
            return;
        }
        System.out.println(result.get());
    }

    public void doRestaurantsByPriceLevel(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("No restaurants found");
            return;
        }
        List<RestaurantSummary> result;
        while (true) {
            System.out.println("Enter a price level (1-4): ");
            try {
                int price = Integer.parseInt(scanner.nextLine().trim());
                result = processor.getRestaurantsByPriceLevel(name, price);  // processor enforces 1-4
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid selection");
            }
        }
        if (result.isEmpty()) {
            System.out.println("No restaurants found");
            return;
        }
        System.out.println(result);
    }

    public void doTopNRestaurants(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String neighborhood = scanner.nextLine().trim();
        if (neighborhood.isBlank()) {
            System.out.println("No restaurants found");
            return;
        }

        double minimumRating;
        while (true) {
            System.out.println("Enter a minimum review rating between 0 and 5.0: ");
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value >= 0.0 && value <= 5.0) {
                    minimumRating = value;
                    break;
                }
            } catch (NumberFormatException e) {
                // Invalid input is handled by the message below.
            }
            System.out.println("Invalid selection");
        }

        String minimumGrade;
        while (true) {
            System.out.println("Enter a minimum inspection grade (A, B, or C): ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("A")) {
                minimumGrade = "A";
                break;
            } else if (input.equalsIgnoreCase("B")) {
                minimumGrade = "B";
                break;
            } else if (input.equalsIgnoreCase("C")) {
                minimumGrade = "C";
                break;
            }
            System.out.println("Invalid selection");
        }

        int n;
        while (true) {
            System.out.println("Enter the number of restaurants to display: ");
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value > 0) {
                    n = value;
                    break;
                }
            } catch (NumberFormatException e) {
                // Invalid input is handled by the message below.
            }
            System.out.println("Invalid selection");
        }

        List<RestaurantSummary> results = processor.getTopNRestaurants(neighborhood, minimumRating, minimumGrade, n);
        if (results.isEmpty()) {
            System.out.println("No restaurants found");
        } else {
            results.forEach(restaurant -> System.out.println(restaurant));
        }
    }

    public void doRestaurantsByCuisine(Scanner scanner) {
        System.out.println("Enter a cuisine type: ");
        String cuisine = scanner.nextLine().trim();
        if (cuisine.isBlank()) {
            System.out.println("No restaurants found");
            return;
        }

        Map<String, List<RestaurantSummary>> results = processor.getRestaurantsByCuisine(cuisine);
        if (results.isEmpty()) {
            System.out.println("No restaurants found");
            return;
        }

        for (Map.Entry<String, List<RestaurantSummary>> entry : results.entrySet()) {
            System.out.println(entry.getKey());
            for (RestaurantSummary restaurant : entry.getValue()) {
                System.out.println(restaurant);
            }
        }
    }

    public void showMenu() {
        System.out.println("1: Show inspection for restaurant");
        System.out.println("2: Show restaurant info");
        System.out.println("3: Get restaurants in neighborhood");
        System.out.println("4: Search by neighborhood and cuisine");
        System.out.println("5: Best restaurants by cuisine in neighborhood");
        System.out.println("6: Show neighborhood report");
        System.out.println("7: Show restaurants by price level");
        System.out.println("8: Top N restaurants by inspection grade and rating");
        System.out.println("9: Restaurants by cuisine");
        System.out.println("0: Exit");
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            showMenu();
            System.out.println("Hello! Please select an option: ");
            String input = scanner.nextLine().trim();
            int option;
            try {
                option = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid selection");
                continue;
            }
            if (option == 1) {
                doInspectionForRestaurant(scanner);
            } else if (option == 2) {
                doRestaurantInfo(scanner);
            } else if (option == 3) {
                doRestaurantsInNeighborhood(scanner);
            } else if (option == 4) {
                doRestaurantsByNeighborhoodAndCuisine(scanner);
            } else if (option == 5) {
                doBestRestaurantsByCuisineInNeighborhood(scanner);
            } else if (option == 6) {
                doNeighborhoodReport(scanner);
            } else if (option == 7) {
                doRestaurantsByPriceLevel(scanner);
            } else if (option == 8) {
                doTopNRestaurants(scanner);
            } else if (option == 9) {
                doRestaurantsByCuisine(scanner);
            } else if (option == 0) {
                break;
            } else {
                System.out.println("Invalid selection");
            }
        }
    }
}
