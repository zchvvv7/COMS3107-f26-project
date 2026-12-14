package restaurant.ui;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.RestaurantSummary;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static javax.swing.BorderFactory.*;

public final class AppGUI {
    private static final Color INK = new Color(0x163B34);
    private static final Color GREEN = new Color(0x12634F);
    private static final Color MINT = new Color(0xD7EFE2);
    private static final Color GOLD = new Color(0xF2BF76);
    private static final Color PAPER = new Color(0xF6F6F0);
    private static final Color LINE = new Color(0xDCE4DD);
    private static final Color MUTED = new Color(0x526963);
    private static final Color ERROR = new Color(0xA43927);
    private static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    private static final Font SMALL = BODY.deriveFont(Font.BOLD, 12f);
    private static final Font TITLE = new Font(Font.SERIF, Font.BOLD, 30);
    private static final String NONE = "No restaurants found";
    private static final String NO_DATA = "No data found";

    private final JFrame frame = new JFrame("Table NYC  |  Restaurant explorer");
    private final JPanel navigation = panel(new GridLayout(0, 1, 0, 4), INK);
    private final JPanel fields = panel(new GridBagLayout(), PAPER);
    private final JPanel results = panel(new BorderLayout(), Color.WHITE);
    private final JLabel title = label("", TITLE, INK);
    private final JLabel hint = label("", BODY, MUTED);
    private final JLabel status = label("", BODY.deriveFont(Font.BOLD), GREEN);
    private final JButton search = button("Search", GREEN, Color.WHITE);
    private final JTextField area = input("Central Harlem");
    private final JTextField cuisine = input("Pizza");
    private final JTextField name = input("Shake Shack");
    private final JTextField price = input("2");
    private final JTextField rating = input("4.0");
    private final JTextField grade = input("B");
    private final JTextField limit = input("10");
    private RestaurantProcessor processor;
    private int option;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppGUI().open());
    }

    private void open() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(900, 600));
        frame.setSize(1130, 750);
        frame.setLocationRelativeTo(null);

        JPanel rail = panel(new BorderLayout(0, 16), INK);
        rail.setBorder(createEmptyBorder(24, 15, 20, 15));
        rail.setPreferredSize(new Dimension(224, 0));
        rail.add(label(" Table NYC", TITLE, Color.WHITE), BorderLayout.NORTH);
        rail.add(navigation);
        navigation.add(label("   EXPLORE", SMALL, GOLD));
        addOption(4, "Neighborhood & cuisine", "Find restaurants by neighborhood and cuisine, ordered by name.");
        addOption(5, "Best by cuisine", "See the highest rated restaurants in each cuisine, including ties.");
        addOption(6, "Neighborhood report", "Compare ratings, inspection scores and price levels for one neighborhood.");
        addOption(7, "Price levels", "Find restaurants at or below your budget, highest price level first.");
        addOption(8, "Top N restaurants", "Set minimums for rating and grade, then choose how many results to show.");
        addOption(9, "Cuisine across NYC", "Browse one cuisine, grouped by neighborhood and ordered by restaurant.");
        navigation.add(label("   DIRECTORY", SMALL, GOLD));
        addOption(1, "Health inspection", "Look up a restaurant's inspection grade, score and violation details.");
        addOption(2, "Restaurant details", "Look up a restaurant by its full name.");
        addOption(3, "All in neighborhood", "Browse all restaurants in a neighborhood in alphabetical order.");
        frame.add(rail, BorderLayout.WEST);

        JPanel page = panel(new BorderLayout(0, 14), PAPER);
        page.setBorder(createEmptyBorder(26, 28, 24, 28));
        JPanel top = panel(new BorderLayout(0, 20), PAPER);
        JPanel heading = panel(new BorderLayout(0, 5), PAPER);
        heading.add(title, BorderLayout.NORTH);
        heading.add(hint);
        top.add(heading, BorderLayout.NORTH);
        top.add(fields);
        top.add(status, BorderLayout.SOUTH);
        page.add(top, BorderLayout.NORTH);
        results.setBorder(createLineBorder(LINE));
        page.add(results);
        frame.add(page);
        search.addActionListener(e -> runSearch());
        ((JButton) navigation.getComponent(1)).doClick(0);
        frame.setVisible(true);
        load();
    }

    private static JPanel panel(LayoutManager layout, Color color) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(color);
        return panel;
    }

    private static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(BODY.deriveFont(Font.BOLD, 13f));
        button.setBorder(createEmptyBorder(10, 12, 10, 12));
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.getModel().addChangeListener(e -> button.setBorder(createCompoundBorder(
                createLineBorder(button.getModel().isRollover() || button.getModel().isPressed()
                        ? GOLD : button.getBackground(), 2, true), createEmptyBorder(8, 10, 8, 10))));
        return button;
    }

    private void addOption(int id, String text, String description) {
        JButton item = button(text, INK, Color.WHITE);
        item.setHorizontalAlignment(SwingConstants.LEFT);
        item.addActionListener(e -> {
            for (Component c : navigation.getComponents()) {
                if (c instanceof JButton) {
                    ((JButton) c).setBorder(createEmptyBorder(10, 12, 10, 12));
                    c.setBackground(c == item ? MINT : INK);
                    c.setForeground(c == item ? INK : Color.WHITE);
                }
            }
            option = id;
            title.setText(text);
            hint.setText(description);
            fields.removeAll();
            if (id <= 2) field("Restaurant name", name, 3);
            else if (id != 9) field("Neighborhood", area, 3);
            if (id == 4 || id == 9) field("Cuisine", cuisine, 2);
            if (id == 7) field("Max price (1–4)", price, 1);
            if (id == 8) {
                field("Min rating (0–5)", rating, 1);
                field("Grade (A–C)", grade, 1);
                field("Results (N)", limit, 1);
            }
            GridBagConstraints end = new GridBagConstraints();
            end.anchor = GridBagConstraints.SOUTH;
            search.setPreferredSize(new Dimension(116, 40));
            fields.add(search, end);
            frame.getRootPane().setDefaultButton(search);
            search.setText(id == 6 ? "View report" : "Search");
            fields.revalidate();
            fields.repaint();
            (id <= 2 ? name : id == 9 ? cuisine : area).requestFocusInWindow();
            message("Ready", "Enter your criteria and press " + search.getText() + ".", false);
        });
        navigation.add(item);
    }

    private static JTextField input(String value) {
        JTextField input = new JTextField(value);
        input.setFont(BODY);
        input.setForeground(INK);
        input.setSelectionColor(MINT);
        input.setBorder(createCompoundBorder(createLineBorder(new Color(0xA8BCB3)),
                createEmptyBorder(7, 9, 7, 9)));
        input.setPreferredSize(new Dimension(90, 40));
        return input;
    }

    private void field(String caption, JTextField input, double weight) {
        JPanel group = panel(new BorderLayout(0, 6), PAPER);
        JLabel label = label(caption, SMALL, INK);
        label.setLabelFor(input);
        group.add(label, BorderLayout.NORTH);
        group.add(input);
        GridBagConstraints cell = new GridBagConstraints();
        cell.weightx = weight;
        cell.fill = GridBagConstraints.HORIZONTAL;
        cell.insets = new Insets(0, 0, 0, 12);
        fields.add(group, cell);
    }

    private void busy(boolean busy) {
        for (Component item : navigation.getComponents()) {
            if (item instanceof JButton) item.setEnabled(!busy);
        }
        for (JTextField input : List.of(area, name, cuisine, price, rating, grade, limit)) {
            input.setEditable(!busy);
        }
        search.setEnabled(!busy);
        frame.setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void load() {
        busy(true);
        message("Loading data…", "Reading restaurant and inspection records.", false);
        CompletableFuture.supplyAsync(() -> new RestaurantProcessor(new RatingReader("ratings.csv"),
                new InspectionReader("inspections.csv"), new ZipCodeReader("nyc-zip-codes.csv")))
                .whenCompleteAsync((data, failure) -> {
                    busy(false);
                    if (failure != null) {
                        search.setText("Retry");
                        message("Unable to load data", "Check all three CSV files in the project folder, then retry.", true);
                        for (Component item : navigation.getComponents()) {
                            if (item instanceof JButton) item.setEnabled(false);
                        }
                        return;
                    }
                    processor = data;
                    search.setText("Search");
                    runSearch();
                }, SwingUtilities::invokeLater);
    }

    private void invalid(JTextField input, String problem, String guidance) {
        message(problem, guidance, true);
        input.requestFocusInWindow();
        input.selectAll();
    }

    private void runSearch() {
        if (processor == null) {
            load();
            return;
        }
        JTextField primary = option <= 2 ? name : option == 9 ? cuisine : area;
        String key = primary.getText().trim();
        String type = cuisine.getText().trim();
        if (key.isBlank() || (option == 4 && type.isBlank())) {
            JTextField missing = key.isBlank() ? primary : cuisine;
            invalid(missing, option <= 3 ? NO_DATA : NONE, missing == area ? "Enter a neighborhood."
                    : missing == name ? "Enter a restaurant name." : "Enter a cuisine type.");
            return;
        }

        // Match the console's prompt order and let the processor handle the search.
        int maxPrice = 0;
        double minimum = 0;
        String letter = grade.getText().trim();
        int count = 0;
        if (option == 7) {
            try {
                maxPrice = Integer.parseInt(price.getText().trim());
            } catch (NumberFormatException ex) {
                invalid(price, "Invalid selection", "Enter a whole number from 1 to 4.");
                return;
            }
        }
        if (option == 8) {
            try {
                minimum = Double.parseDouble(rating.getText().trim());
            } catch (NumberFormatException ex) {
                minimum = Double.NaN;
            }
            if (!(minimum >= 0 && minimum <= 5)) {
                invalid(rating, "Invalid selection", "Enter a minimum rating from 0 to 5.");
                return;
            }
            if (!letter.matches("(?i)[ABC]")) {
                invalid(grade, "Invalid selection", "Enter A, B or C as the minimum inspection grade.");
                return;
            }
            try {
                count = Integer.parseInt(limit.getText().trim());
            } catch (NumberFormatException ex) {
                count = 0;
            }
            if (count < 1) {
                invalid(limit, "Invalid selection", "Enter a positive whole number for N.");
                return;
            }
        }
        submit(key, type, maxPrice, minimum, letter, count);
    }

    // Run processor calls off the event thread. Only the returned action updates Swing.
    private void submit(String key, String type, int maxPrice, double minimum, String letter, int count) {
        busy(true);
        message("Searching…", "Looking up matching records.", false);
        int id = option;
        CompletableFuture.<Runnable>supplyAsync(() -> {
            switch (id) {
                case 1:
                    Inspection inspection = processor.getInspectionForRestaurant(key).orElse(null);
                    return () -> showInspection(inspection);
                case 2:
                    List<RestaurantSummary> info = processor.getRestaurantInfo(key).map(List::of).orElseGet(List::of);
                    return () -> showRows(info);
                case 3:
                    List<RestaurantSummary> all = processor.getRestaurantsInNeighborhood(key);
                    return () -> showRows(all);
                case 4:
                    List<RestaurantSummary> matches = processor.getRestaurantsByNeighborhoodAndCuisine(key, type);
                    return () -> showRows(matches);
                case 5:
                    List<RestaurantSummary> best = processor.getBestRestaurantsByCuisineInNeighborhood(key);
                    return () -> showRows(best);
                case 6:
                    NeighborhoodReport report = processor.getNeighborhoodReport(key).orElse(null);
                    return () -> showReport(report);
                case 7:
                    List<RestaurantSummary> affordable = processor.getRestaurantsByPriceLevel(key, maxPrice);
                    return () -> showRows(affordable);
                case 8:
                    List<RestaurantSummary> top = processor.getTopNRestaurants(key, minimum, letter, count);
                    return () -> showRows(top);
                case 9:
                    Map<String, List<RestaurantSummary>> groups = processor.getRestaurantsByCuisine(key);
                    return () -> showGroups(groups);
                default:
                    throw new IllegalArgumentException("Invalid selection");
            }
        }).whenCompleteAsync((display, failure) -> {
            busy(false);
            if (failure == null) {
                display.run();
            } else if (id == 7 && failure.getCause() instanceof IllegalArgumentException) {
                invalid(price, "Invalid selection", "Enter a whole number from 1 to 4.");
            } else if (id == 6 && failure.getCause() instanceof IllegalStateException) {
                message(NO_DATA, "The report needs numeric ratings, prices and inspection scores.", true);
            } else {
                message("Search failed", "Check your input and try again.", true);
            }
        }, SwingUtilities::invokeLater);
    }

    private void display(String text, Color color, JComponent content) {
        status.setText(text);
        status.setForeground(color);
        results.removeAll();
        results.add(content);
        results.revalidate();
        results.repaint();
    }

    private void message(String text, String guidance, boolean error) {
        JLabel note = label(guidance, BODY, MUTED);
        note.setHorizontalAlignment(SwingConstants.CENTER);
        display(text, error ? ERROR : GREEN, note);
    }

    private void empty() {
        message(option <= 3 ? NO_DATA : NONE, "Try a different name or change your search criteria.", true);
    }

    private static JTextArea textArea(String value) {
        JTextArea text = new JTextArea(value);
        text.setEditable(false);
        text.setWrapStyleWord(true);
        text.setLineWrap(true);
        text.setFont(BODY);
        text.setForeground(INK);
        text.setBackground(Color.WHITE);
        text.setBorder(createEmptyBorder(10, 14, 10, 14));
        return text;
    }

    private static JScrollPane scroll(JComponent component) {
        JScrollPane pane = new JScrollPane(component);
        pane.setBorder(null);
        pane.getViewport().setBackground(Color.WHITE);
        pane.getVerticalScrollBar().setUnitIncrement(18);
        return pane;
    }

    private void showRows(List<RestaurantSummary> rows) {
        showGroups(rows.isEmpty() ? Map.of() : Map.of("", rows));
    }

    private void showGroups(Map<String, List<RestaurantSummary>> groups) {
        if (groups.isEmpty()) {
            empty();
            return;
        }
        boolean grouped = option == 9;
        DefaultTableModel model = new DefaultTableModel();
        if (grouped) model.addColumn("Neighborhood");
        for (String column : List.of("Restaurant", "Cuisine", "Rating", "Price", "Grade", "Score")) {
            model.addColumn(column);
        }
        List<RestaurantSummary> details = new ArrayList<>();
        // Preserve the processor's ordering, including every tied winner.
        groups.forEach((neighborhood, restaurants) -> {
            for (RestaurantSummary r : restaurants) {
                List<String> row = new ArrayList<>();
                if (grouped) row.add(neighborhood);
                Collections.addAll(row, r.restaurant, r.cuisine, r.rating,
                        r.priceLevel, r.inspectionGrade, r.inspectionScore);
                model.addRow(row.toArray());
                details.add(r);
            }
        });
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(BODY);
        table.setForeground(INK);
        table.setRowHeight(36);
        table.setGridColor(LINE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(MINT);
        table.setSelectionForeground(INK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(INK);
        header.setForeground(Color.WHITE);
        header.setBorder(createEmptyBorder(0, 8, 0, 0));
        table.getTableHeader().setFont(SMALL);
        table.getTableHeader().setDefaultRenderer(header);
        table.setIntercellSpacing(new Dimension(8, 1));
        int[] widths = grouped ? new int[]{156, 216, 155, 65, 55, 60, 58}
                : new int[]{250, 186, 72, 65, 68, 65};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane grid = scroll(table);
        grid.getViewport().addChangeListener(e -> {
            int mode = grid.getViewport().getWidth() < (grouped ? 750 : 635)
                    ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_ALL_COLUMNS;
            if (mode != table.getAutoResizeMode()) table.setAutoResizeMode(mode);
        });
        JTextArea detail = textArea("");
        detail.setRows(3);
        detail.setBackground(new Color(0xEFF5EF));
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                String prefix = grouped ? model.getValueAt(row, 0) + "  /  " : "";
                detail.setText(prefix + details.get(row));
                detail.setCaretPosition(0);
            }
        });
        table.setRowSelectionInterval(0, 0);
        JPanel view = panel(new BorderLayout(), Color.WHITE);
        view.add(grid);
        view.add(scroll(detail), BorderLayout.SOUTH);
        int size = details.size();
        String summary = size + (size == 1 ? " restaurant" : " restaurants");
        if (grouped) summary += " in " + groups.size() + (groups.size() == 1 ? " neighborhood" : " neighborhoods");
        display(summary + "    /    Select a row for details", GREEN, view);
    }

    private void showReport(NeighborhoodReport report) {
        if (report == null) {
            empty();
            return;
        }
        JPanel metrics = panel(new GridLayout(2, 2, 1, 1), LINE);
        metrics.add(metric("Restaurants", String.valueOf(report.numRestaurants)));
        metrics.add(metric("Average review rating", String.format("%.2f", report.avgRating)));
        metrics.add(metric("Average inspection score", String.format("%.2f", report.avgInspectionScore)));
        metrics.add(metric("Average price level", String.format("%.2f", report.avgPriceLevel)));
        JPanel view = panel(new BorderLayout(), Color.WHITE);
        view.add(metrics);
        JTextArea common = textArea("Most common cuisines\n" + String.join(", ", report.mostCommonCuisines));
        common.setRows(3);
        common.setBackground(MINT);
        view.add(scroll(common), BorderLayout.SOUTH);
        display("Report for " + report.neighborhood, GREEN, view);
    }

    private static JPanel metric(String caption, String value) {
        JPanel tile = panel(new GridLayout(2, 1), Color.WHITE);
        tile.setBorder(createEmptyBorder(8, 20, 8, 20));
        JLabel heading = label(caption, BODY, MUTED);
        heading.setVerticalAlignment(SwingConstants.BOTTOM);
        tile.add(heading);
        JLabel number = label(value, TITLE, GREEN);
        number.setVerticalAlignment(SwingConstants.TOP);
        tile.add(number);
        return tile;
    }

    private void showInspection(Inspection inspection) {
        if (inspection == null) {
            empty();
            return;
        }
        JPanel view = panel(new BorderLayout(), Color.WHITE);
        JPanel metrics = panel(new GridLayout(1, 2, 1, 0), LINE);
        metrics.add(metric("Inspection grade", inspection.grade));
        metrics.add(metric("Inspection score", inspection.score));
        view.add(metrics, BorderLayout.NORTH);
        JTextArea description = textArea(inspection.restaurant + "\n" + inspection.street + ", "
                + inspection.borough + " " + inspection.zip + "\n\nGrade date: " + inspection.gradeDate
                + "\nCritical flag: " + inspection.flag + "\n\nViolation\n" + inspection.violation);
        view.add(scroll(description));
        display("Inspection found", GREEN, view);
    }
}
