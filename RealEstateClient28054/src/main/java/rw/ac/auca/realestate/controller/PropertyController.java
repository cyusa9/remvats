package rw.ac.auca.realestate.controller;

import rw.ac.auca.realestate.client.RMIClientFactory;
import rw.ac.auca.realestate.client.Result;
import rw.ac.auca.realestate.entity.Property;

import java.util.Collections;
import java.util.List;

/**
 * Headless controller for Property operations.
 * Returns Result objects instead of showing UI dialogs.
 */
public class PropertyController {

    public List<Property> loadAll() {
        try {
            return RMIClientFactory.getPropertyService().getAllProperties();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<Property> search(String city, String type) {
        try {
            return RMIClientFactory.getPropertyService().searchProperties(city, type);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public Property findById(long id) {
        try {
            return RMIClientFactory.getPropertyService().getPropertyById(id);
        } catch (Exception e) {
            return null;
        }
    }

    public Result<Void> add(Property property) {
        try {
            boolean ok = RMIClientFactory.getPropertyService().addProperty(property);
            return ok ? Result.success(null) 
                      : Result.failure("Save failed. Please ensure all required fields are valid (e.g. Area > 10m²).");
        } catch (Exception e) {
            return Result.failure("Server error: " + e.getMessage());
        }
    }

    public Result<Void> update(Property property) {
        try {
            boolean ok = RMIClientFactory.getPropertyService().updateProperty(property);
            return ok ? Result.success(null) : Result.failure("Update failed. The property might have been deleted.");
        } catch (Exception e) {
            return Result.failure("Server connectivity error: " + e.getMessage());
        }
    }

    public Result<Void> delete(long id) {
        try {
            boolean ok = RMIClientFactory.getPropertyService().deleteProperty(id);
            return ok ? Result.success(null) : Result.failure("Delete failed. Property might be linked to existing valuations.");
        } catch (Exception e) {
            return Result.failure("Server error: " + e.getMessage());
        }
    }
}
