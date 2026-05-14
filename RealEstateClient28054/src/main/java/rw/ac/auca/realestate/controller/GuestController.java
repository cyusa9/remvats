package rw.ac.auca.realestate.controller;

import rw.ac.auca.realestate.client.RMIClientFactory;
import rw.ac.auca.realestate.entity.MarketTrend;
import rw.ac.auca.realestate.entity.Property;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for the public GuestFrame.
 * Removes all direct RMIClientFactory calls from the view layer.
 */
public class GuestController {

    // ── Properties ────────────────────────────────────────────────────────

    /** Load all properties, optionally filtered by status client-side. */
    public List<Property> loadProperties(String city, String type, String status) {
        try {
            List<Property> list;
            if (city == null && type == null) {
                list = RMIClientFactory.getPropertyService().getAllProperties();
            } else {
                list = RMIClientFactory.getPropertyService().searchProperties(city, type);
            }
            if (status != null) {
                list = list.stream()
                    .filter(p -> status.equals(p.getStatus()))
                    .collect(Collectors.toList());
            }
            return list;
        } catch (Exception e) {
            System.err.println("[GuestController] loadProperties error: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // ── Market Trends ─────────────────────────────────────────────────────

    public List<MarketTrend> loadAllTrends() {
        try {
            return RMIClientFactory.getMarketTrendService().getAllTrends();
        } catch (Exception e) {
            System.err.println("[GuestController] loadAllTrends error: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<MarketTrend> loadTrendsByCityAndYear(String city, int year) {
        try {
            return RMIClientFactory.getMarketTrendService().getTrendsByCityAndYear(city, year);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<MarketTrend> loadTrendsByPropertyType(String propertyType) {
        try {
            return RMIClientFactory.getMarketTrendService().getTrendsByPropertyType(propertyType);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
