package restaurant.ui;

import java.util.List;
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

    public void showMenu() {
        System.out.println("1: Show inspection for restaurant\n2: Show restaurant info\n3: Get restaurants in neighborhood\n4: Show neighborhood report\n5: Show restaurants by price level\n0: Exit");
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
                doNeighborhoodReport(scanner);
            } else if (option == 5) {
                doRestaurantsByPriceLevel(scanner);
            } else if (option == 0) {
                break;
            } else {
                System.out.println("Invalid selection");
            }
        }
    }
}