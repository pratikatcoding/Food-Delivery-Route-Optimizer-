package com.foodroute;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

/** Custom-drawn schematic city network; the highlighted edges form the chosen route. */
public final class CityMapPanel extends JPanel {
    private final Graph graph;
    private List<String> highlightedPath = Collections.emptyList();
    private String source;
    private String destination;

    private static final Color BG = new Color(14, 23, 38);
    private static final Color ROAD = new Color(54, 70, 91);
    private static final Color ROUTE = new Color(45, 212, 153);
    private static final Color NODE = new Color(91, 111, 139);

    public CityMapPanel(Graph graph) {
        this.graph = graph;
        setBackground(BG);
        setPreferredSize(new Dimension(700, 480));
        setMinimumSize(new Dimension(400, 300));
    }

    public void showRoute(RouteResult result) {
        highlightedPath = result == null ? Collections.emptyList() : result.getPath();
        source = highlightedPath.isEmpty() ? null : highlightedPath.get(0);
        destination = highlightedPath.isEmpty() ? null : highlightedPath.get(highlightedPath.size() - 1);
        repaint();
    }

    public void clearRoute() {
        highlightedPath = Collections.emptyList();
        source = null;
        destination = null;
        repaint();
    }

    private Map<String, Point2D.Double> positions() {
        Map<String, Point2D.Double> p = new LinkedHashMap<>();
        // Stable positions for the supplied demo city.
        p.put("Restaurant", new Point2D.Double(.12, .50));
        p.put("Central Market", new Point2D.Double(.34, .25));
        p.put("City Square", new Point2D.Double(.36, .72));
        p.put("River Bridge", new Point2D.Double(.57, .43));
        p.put("Tech Park", new Point2D.Double(.73, .20));
        p.put("University", new Point2D.Double(.78, .70));
        p.put("Customer", new Point2D.Double(.91, .48));
        p.put("Old Town", new Point2D.Double(.53, .88));
        p.put("Hospital", new Point2D.Double(.18, .86));

        List<String> unknown = new ArrayList<>();
        for (String name : graph.getLocations()) if (!p.containsKey(name)) unknown.add(name);
        int n = unknown.size();
        for (int i = 0; i < n; i++) {
            double angle = -Math.PI / 2 + (2 * Math.PI * i / Math.max(1, n));
            p.put(unknown.get(i), new Point2D.Double(.5 + .38 * Math.cos(angle), .5 + .38 * Math.sin(angle)));
        }
        return p;
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g.setColor(new Color(24, 37, 56));
        for (int x = 0; x < w; x += 32) g.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 32) g.drawLine(0, y, w, y);

        Map<String, Point2D.Double> pos = positions();
        Map<String, Point> pixels = new HashMap<>();
        int pad = 48;
        for (Map.Entry<String, Point2D.Double> e : pos.entrySet()) {
            pixels.put(e.getKey(), new Point(pad + (int)(e.getValue().x * (w - 2 * pad)),
                    pad + (int)(e.getValue().y * (h - 2 * pad))));
        }

        Set<String> routeEdges = new HashSet<>();
        for (int i = 0; i + 1 < highlightedPath.size(); i++) {
            routeEdges.add(edgeKey(highlightedPath.get(i), highlightedPath.get(i + 1)));
        }

        // Draw each undirected road once.
        Set<String> drawn = new HashSet<>();
        for (String from : graph.getLocations()) {
            Point a = pixels.get(from);
            if (a == null) continue;
            for (Edge edge : graph.getNeighbours(from)) {
                String key = edgeKey(from, edge.getTo());
                if (!drawn.add(key)) continue;
                Point b = pixels.get(edge.getTo());
                if (b == null) continue;
                boolean active = routeEdges.contains(key);
                g.setStroke(new BasicStroke(active ? 4.5f : 2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(active ? ROUTE : ROAD);
                g.drawLine(a.x, a.y, b.x, b.y);
                int mx = (a.x + b.x) / 2, my = (a.y + b.y) / 2;
                g.setFont(new Font("SansSerif", Font.BOLD, 11));
                String label = String.valueOf(edge.getWeight());
                FontMetrics fm = g.getFontMetrics();
                g.setColor(new Color(14, 23, 38));
                g.fillRoundRect(mx - fm.stringWidth(label)/2 - 5, my - 10, fm.stringWidth(label)+10, 19, 8, 8);
                g.setColor(active ? ROUTE : new Color(160, 177, 198));
                g.drawString(label, mx - fm.stringWidth(label)/2, my + 4);
            }
        }

        for (String name : graph.getLocations()) {
            Point point = pixels.get(name);
            if (point == null) continue;
            boolean endpoint = name.equals(source) || name.equals(destination);
            int radius = endpoint ? 13 : 9;
            g.setColor(name.equals(source) ? new Color(59, 130, 246) :
                    name.equals(destination) ? ROUTE : NODE);
            g.fillOval(point.x-radius, point.y-radius, radius*2, radius*2);
            g.setColor(new Color(225, 235, 247));
            g.setStroke(new BasicStroke(2));
            g.drawOval(point.x-radius, point.y-radius, radius*2, radius*2);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            g.drawString(name, point.x - g.getFontMetrics().stringWidth(name)/2, point.y + radius + 17);
        }

        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.setColor(new Color(145, 163, 185));
        g.drawString("SCHEMATIC ROAD NETWORK  •  EDGE LABELS = KM", 18, 22);
        g.dispose();
    }

    private String edgeKey(String a, String b) {
        return a.compareToIgnoreCase(b) <= 0 ? a + "||" + b : b + "||" + a;
    }
}
