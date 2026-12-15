package com.foodroute;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/** Main Swing application for Food Delivery Route Optimizer. */
public final class Main {
    private static final Color BG = new Color(10, 17, 29);
    private static final Color PANEL = new Color(20, 31, 49);
    private static final Color PANEL_2 = new Color(26, 40, 61);
    private static final Color TEXT = new Color(235, 242, 250);
    private static final Color MUTED = new Color(145, 163, 185);
    private static final Color GREEN = new Color(45, 212, 153);
    private static final Color BLUE = new Color(79, 140, 255);

    private final Graph graph = new Graph();
    private final RouteOptimizer optimizer = new RouteOptimizer(graph);
    private JFrame frame;
    private CityMapPanel mapPanel;
    private JComboBox<String> sourceBox, destinationBox;
    private JLabel distanceValue, etaValue, stopsValue, statusLabel, routeText, visitedValue;
    private DefaultListModel<String> roadModel;
    private JTextArea activityLog;
    private int deliveriesCalculated = 0;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().start());
    }

    private void start() {
        seedDemoCity();
        buildUI();
    }

    private void seedDemoCity() {
        String[] locations = {"Restaurant", "Central Market", "City Square", "River Bridge",
                "Tech Park", "University", "Customer", "Old Town", "Hospital"};
        for (String location : locations) graph.addLocation(location);
        graph.addRoad("Restaurant", "Central Market", 4);
        graph.addRoad("Restaurant", "City Square", 2);
        graph.addRoad("City Square", "Central Market", 1);
        graph.addRoad("Central Market", "River Bridge", 5);
        graph.addRoad("City Square", "River Bridge", 8);
        graph.addRoad("River Bridge", "Tech Park", 3);
        graph.addRoad("River Bridge", "Customer", 4);
        graph.addRoad("Tech Park", "Customer", 1);
        graph.addRoad("City Square", "Hospital", 3);
        graph.addRoad("Hospital", "Old Town", 5);
        graph.addRoad("Old Town", "University", 2);
        graph.addRoad("University", "Customer", 4);
        graph.addRoad("River Bridge", "University", 3);
    }

    private void buildUI() {
        frame = new JFrame("RoutePilot | Food Delivery Route Optimizer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1120, 760));
        frame.setSize(1380, 900);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout(0, 0));
        frame.add(buildHeader(), BorderLayout.NORTH);
        frame.add(buildMainContent(), BorderLayout.CENTER);
        frame.add(buildFooter(), BorderLayout.SOUTH);
        refreshLocationBoxes();
        refreshRoadList();
        frame.setVisible(true);
        calculateRoute();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL);
        header.setBorder(new EmptyBorder(18, 26, 18, 26));
        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 3));
        brand.setOpaque(false);
        JLabel title = label("ROUTEPILOT", 22, TEXT, Font.BOLD);
        JLabel subtitle = label("FOOD DELIVERY ROUTE OPTIMIZER  /  DSA PROJECT", 10, MUTED, Font.BOLD);
        brand.add(title); brand.add(subtitle);
        header.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 5));
        right.setOpaque(false);
        JLabel live = label("●  SYSTEM READY", 11, GREEN, Font.BOLD);
        JLabel tech = label("JAVA 11  •  DIJKSTRA  •  MIN-HEAP", 10, MUTED, Font.BOLD);
        right.add(tech); right.add(live);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JComponent buildMainContent() {
        JPanel outer = new JPanel(new BorderLayout(16, 16));
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(18, 22, 12, 22));

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.add(statCard("CITY LOCATIONS", String.valueOf(graph.getLocations().size()), "Graph vertices", BLUE));
        stats.add(statCard("CONNECTED ROADS", String.valueOf(graph.getRoadCount()), "Bidirectional edges", GREEN));
        distanceValue = label("-- km", 24, TEXT, Font.BOLD);
        stats.add(statCard("OPTIMAL DISTANCE", distanceValue, "Shortest known path", GREEN));
        etaValue = label("-- min", 24, TEXT, Font.BOLD);
        stats.add(statCard("ESTIMATED ETA", etaValue, "At 25 km/h average", BLUE));

        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);
        JPanel mapCard = cardPanel();
        mapCard.setLayout(new BorderLayout(0, 10));
        mapCard.setBorder(new EmptyBorder(16, 16, 12, 16));
        JPanel mapHeading = new JPanel(new BorderLayout());
        mapHeading.setOpaque(false);
        mapHeading.add(label("CITY NETWORK", 14, TEXT, Font.BOLD), BorderLayout.WEST);
        mapHeading.add(label("LIVE ROUTE VISUALIZATION", 10, MUTED, Font.BOLD), BorderLayout.EAST);
        mapPanel = new CityMapPanel(graph);
        mapPanel.setBorder(new LineBorder(new Color(43, 59, 81), 1, true));
        mapCard.add(mapHeading, BorderLayout.NORTH);
        mapCard.add(mapPanel, BorderLayout.CENTER);
        mapCard.add(buildLegend(), BorderLayout.SOUTH);

        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(310, 10));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.add(buildRouteCard());
        side.add(Box.createVerticalStrut(12));
        side.add(buildManageCard());
        center.add(mapCard, BorderLayout.CENTER);
        center.add(side, BorderLayout.EAST);

        JPanel lower = new JPanel(new GridLayout(1, 2, 12, 0));
        lower.setOpaque(false);
        lower.add(buildRouteDetailsCard());
        lower.add(buildActivityCard());

        JPanel stack = new JPanel(new BorderLayout(0, 14));
        stack.setOpaque(false);
        stack.add(stats, BorderLayout.NORTH);
        stack.add(center, BorderLayout.CENTER);
        stack.add(lower, BorderLayout.SOUTH);
        outer.add(stack, BorderLayout.CENTER);
        return outer;
    }

    private JPanel buildRouteCard() {
        JPanel p = cardPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.add(label("FIND BEST ROUTE", 14, TEXT, Font.BOLD));
        p.add(Box.createVerticalStrut(14));
        p.add(label("PICKUP LOCATION", 10, MUTED, Font.BOLD));
        sourceBox = comboBox();
        p.add(sourceBox);
        p.add(Box.createVerticalStrut(10));
        p.add(label("DROP-OFF LOCATION", 10, MUTED, Font.BOLD));
        destinationBox = comboBox();
        p.add(destinationBox);
        p.add(Box.createVerticalStrut(14));
        JButton calculate = primaryButton("⚡  OPTIMIZE DELIVERY ROUTE");
        calculate.addActionListener(e -> calculateRoute());
        p.add(calculate);
        p.add(Box.createVerticalStrut(14));
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(49, 65, 87));
        p.add(sep);
        p.add(Box.createVerticalStrut(12));
        p.add(label("OPTIMIZATION RESULT", 10, MUTED, Font.BOLD));
        routeText = label("Choose locations to begin.", 13, TEXT, Font.BOLD);
        routeText.setAlignmentX(Component.LEFT_ALIGNMENT);
        routeText.setMaximumSize(new Dimension(280, 80));
        p.add(Box.createVerticalStrut(8));
        p.add(routeText);
        p.add(Box.createVerticalStrut(12));
        JPanel mini = new JPanel(new GridLayout(1, 2, 8, 0));
        mini.setOpaque(false);
        stopsValue = label("--", 18, GREEN, Font.BOLD);
        visitedValue = label("--", 18, BLUE, Font.BOLD);
        mini.add(smallMetric("ROUTE STOPS", stopsValue));
        mini.add(smallMetric("NODES VISITED", visitedValue));
        p.add(mini);
        statusLabel = label("Ready to calculate", 10, GREEN, Font.BOLD);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(Box.createVerticalStrut(12));
        p.add(statusLabel);
        return p;
    }

    private JPanel buildManageCard() {
        JPanel p = cardPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(15, 16, 15, 16));
        p.add(label("NETWORK MANAGEMENT", 13, TEXT, Font.BOLD));
        p.add(Box.createVerticalStrut(10));
        JButton addLocation = secondaryButton("+  Add location");
        addLocation.addActionListener(e -> addLocationDialog());
        JButton addRoad = secondaryButton("+  Add / update road");
        addRoad.addActionListener(e -> addRoadDialog());
        p.add(addLocation); p.add(Box.createVerticalStrut(8)); p.add(addRoad);
        p.add(Box.createVerticalStrut(8));
        p.add(label("ROAD CONNECTIONS", 10, MUTED, Font.BOLD));
        roadModel = new DefaultListModel<>();
        JList<String> roads = new JList<>(roadModel);
        roads.setBackground(new Color(14, 23, 38));
        roads.setForeground(new Color(194, 208, 226));
        roads.setFont(new Font("SansSerif", Font.PLAIN, 11));
        roads.setVisibleRowCount(5);
        JScrollPane scroll = new JScrollPane(roads);
        scroll.setBorder(new LineBorder(new Color(43, 59, 81), 1, true));
        scroll.getViewport().setBackground(new Color(14, 23, 38));
        p.add(scroll);
        return p;
    }

    private JPanel buildRouteDetailsCard() {
        JPanel p = cardPanel();
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(13, 16, 13, 16));
        p.add(label("DELIVERY BREAKDOWN", 12, TEXT, Font.BOLD), BorderLayout.NORTH);
        JTextArea detail = new JTextArea("Select a route to see its step-by-step breakdown.");
        detail.setName("routeDetails");
        detail.setEditable(false);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setOpaque(false);
        detail.setForeground(MUTED);
        detail.setFont(new Font("SansSerif", Font.PLAIN, 12));
        p.add(detail, BorderLayout.CENTER);
        p.putClientProperty("details", detail);
        return p;
    }

    private JPanel buildActivityCard() {
        JPanel p = cardPanel();
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(13, 16, 13, 16));
        p.add(label("SYSTEM ACTIVITY", 12, TEXT, Font.BOLD), BorderLayout.NORTH);
        activityLog = new JTextArea();
        activityLog.setEditable(false);
        activityLog.setLineWrap(true);
        activityLog.setWrapStyleWord(true);
        activityLog.setBackground(new Color(14, 23, 38));
        activityLog.setForeground(new Color(164, 185, 207));
        activityLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JScrollPane scroll = new JScrollPane(activityLog);
        scroll.setBorder(new LineBorder(new Color(43, 59, 81), 1, true));
        p.add(scroll, BorderLayout.CENTER);
        log("Application initialized. Demo city graph loaded.");
        log("Graph: " + graph.getLocations().size() + " vertices, " + graph.getRoadCount() + " roads.");
        return p;
    }

    private JPanel buildLegend() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 5));
        p.setOpaque(false);
        p.add(legendDot(BLUE, "Restaurant"));
        p.add(legendDot(GREEN, "Customer / optimized route"));
        p.add(legendDot(new Color(91,111,139), "Road junction"));
        p.add(label("Numbers on roads = distance in km", 10, MUTED, Font.PLAIN));
        return p;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL);
        p.setBorder(new EmptyBorder(9, 22, 9, 22));
        p.add(label("ROUTEPILOT  •  DATA STRUCTURES & ALGORITHMS PROJECT", 9, MUTED, Font.BOLD), BorderLayout.WEST);
        p.add(label("GRAPH  /  DIJKSTRA  /  PRIORITY QUEUE  /  HASHMAP", 9, MUTED, Font.BOLD), BorderLayout.EAST);
        return p;
    }

    private JPanel statCard(String title, String value, String hint, Color accent) {
        return statCard(title, label(value, 24, TEXT, Font.BOLD), hint, accent);
    }
    private JPanel statCard(String title, JLabel value, String hint, Color accent) {
        JPanel p = cardPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(12, 15, 12, 15));
        p.add(label(title, 9, MUTED, Font.BOLD));
        p.add(Box.createVerticalStrut(5));
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(value);
        p.add(Box.createVerticalStrut(3));
        p.add(label(hint, 10, accent, Font.PLAIN));
        return p;
    }

    private JPanel smallMetric(String title, JLabel value) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(label(title, 9, MUTED, Font.BOLD));
        p.add(value);
        return p;
    }

    private JPanel legendDot(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        JLabel dot = label("●", 12, color, Font.BOLD);
        p.add(dot); p.add(label(text, 10, MUTED, Font.PLAIN));
        return p;
    }

    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(PANEL);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(37, 53, 75), 1, true),
                new EmptyBorder(1, 1, 1, 1)));
        return p;
    }

    private JLabel label(String text, int size, Color color, int style) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        return l;
    }

    private JComboBox<String> comboBox() {
        JComboBox<String> box = new JComboBox<>();
        box.setBackground(PANEL_2);
        box.setForeground(TEXT);
        box.setFont(new Font("SansSerif", Font.PLAIN, 12));
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        return box;
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(GREEN);
        b.setForeground(new Color(8, 24, 26));
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(12, 10, 12, 10));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(PANEL_2);
        b.setForeground(TEXT);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(new Color(55, 75, 101), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void refreshLocationBoxes() {
        if (sourceBox == null) return;
        String oldSource = (String) sourceBox.getSelectedItem();
        String oldDest = (String) destinationBox.getSelectedItem();
        sourceBox.removeAllItems(); destinationBox.removeAllItems();
        for (String name : graph.getLocations()) {
            sourceBox.addItem(name); destinationBox.addItem(name);
        }
        if (oldSource != null) sourceBox.setSelectedItem(oldSource);
        if (oldDest != null) destinationBox.setSelectedItem(oldDest);
        if (sourceBox.getSelectedItem() == null && sourceBox.getItemCount() > 0) sourceBox.setSelectedIndex(0);
        if (destinationBox.getItemCount() > 1 && destinationBox.getSelectedItem() == null) destinationBox.setSelectedIndex(1);
    }

    private void refreshRoadList() {
        if (roadModel == null) return;
        roadModel.clear();
        for (String from : graph.getLocations()) {
            for (Edge edge : graph.getNeighbours(from)) {
                if (from.compareToIgnoreCase(edge.getTo()) < 0)
                    roadModel.addElement(from + "  ↔  " + edge.getTo() + "     " + edge.getWeight() + " km");
            }
        }
    }

    private void calculateRoute() {
        if (sourceBox == null || destinationBox == null) return;
        String source = (String) sourceBox.getSelectedItem();
        String destination = (String) destinationBox.getSelectedItem();
        if (source == null || destination == null) return;
        try {
            RouteResult result = optimizer.findShortestPath(source, destination);
            deliveriesCalculated++;
            if (!result.isReachable()) {
                mapPanel.clearRoute();
                distanceValue.setText("N/A"); etaValue.setText("N/A");
                stopsValue.setText("0"); visitedValue.setText(String.valueOf(result.getVisitedNodes()));
                routeText.setText("No connected route found.");
                statusLabel.setText("● DESTINATION UNREACHABLE");
                log("No path found from " + source + " to " + destination + ".");
                updateDetails("No route exists between the selected locations.");
                return;
            }
            mapPanel.showRoute(result);
            distanceValue.setText(result.getTotalDistance() + " km");
            int eta = (int)Math.ceil(result.getTotalDistance() * 60.0 / 25.0);
            etaValue.setText(eta + " min");
            stopsValue.setText(String.valueOf(result.getPath().size()));
            visitedValue.setText(String.valueOf(result.getVisitedNodes()));
            routeText.setText("<html>" + String.join(" <font color='#2dd499'>→</font> ", result.getPath()) + "</html>");
            statusLabel.setText("● ROUTE OPTIMIZED SUCCESSFULLY");
            log("Optimized: " + source + " -> " + destination + " | " + result.getTotalDistance() + " km");
            updateDetails(buildBreakdown(result, eta));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Route error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String buildBreakdown(RouteResult result, int eta) {
        StringBuilder s = new StringBuilder("OPTIMAL DELIVERY PATH\n\n");
        List<String> path = result.getPath();
        for (int i = 0; i < path.size(); i++) {
            s.append(String.format("%02d   %s%s", i + 1, path.get(i), i == 0 ? "  (PICKUP)" :
                    i == path.size() - 1 ? "  (DROPOFF)" : ""));
            if (i < path.size() - 1) {
                int weight = roadWeight(path.get(i), path.get(i + 1));
                s.append("\n      │  ").append(weight).append(" km\n      ▼\n");
            }
        }
        s.append("\nTOTAL DISTANCE       ").append(result.getTotalDistance()).append(" km");
        s.append("\nESTIMATED TIME       ").append(eta).append(" minutes");
        s.append("\nNODES VISITED        ").append(result.getVisitedNodes());
        s.append("\n\nETA assumes an illustrative average speed of 25 km/h.");
        return s.toString();
    }

    private int roadWeight(String a, String b) {
        for (Edge edge : graph.getNeighbours(a)) if (edge.getTo().equals(b)) return edge.getWeight();
        return 0;
    }

    private void updateDetails(String text) {
        // Find the details text area by walking the lower panel component tree.
        findAndSetDetails(frame.getContentPane(), text);
    }

    private boolean findAndSetDetails(Container parent, String text) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JTextArea && "routeDetails".equals(c.getName())) {
                ((JTextArea)c).setText(text);
                return true;
            }
            if (c instanceof Container && findAndSetDetails((Container)c, text)) return true;
        }
        return false;
    }

    private void addLocationDialog() {
        String name = JOptionPane.showInputDialog(frame, "Enter a new location name:", "Add location", JOptionPane.PLAIN_MESSAGE);
        if (name == null) return;
        try {
            boolean exists = graph.contains(name.trim());
            graph.addLocation(name);
            refreshLocationBoxes(); refreshRoadList(); mapPanel.repaint();
            log((exists ? "Location already existed: " : "Added location: ") + name.trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid location", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addRoadDialog() {
        JComboBox<String> from = new JComboBox<>();
        JComboBox<String> to = new JComboBox<>();
        for (String location : graph.getLocations()) { from.addItem(location); to.addItem(location); }
        JTextField weight = new JTextField("3");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("From")); form.add(from);
        form.add(new JLabel("To")); form.add(to);
        form.add(new JLabel("Distance (km)")); form.add(weight);
        int choice = JOptionPane.showConfirmDialog(frame, form, "Add / update bidirectional road",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;
        try {
            int km = Integer.parseInt(weight.getText().trim());
            graph.addRoad((String)from.getSelectedItem(), (String)to.getSelectedItem(), km);
            refreshRoadList(); mapPanel.repaint();
            log("Road updated: " + from.getSelectedItem() + " <-> " + to.getSelectedItem() + " (" + km + " km).");
            calculateRoute();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Distance must be a whole number.", "Invalid distance", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid road", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void log(String message) {
        if (activityLog == null) return;
        activityLog.append("› " + message + "\n");
        activityLog.setCaretPosition(activityLog.getDocument().getLength());
    }
}
