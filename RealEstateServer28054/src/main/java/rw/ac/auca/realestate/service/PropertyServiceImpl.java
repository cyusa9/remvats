package rw.ac.auca.realestate.service;

import rw.ac.auca.realestate.dao.IPropertyDAO;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.remote.IPropertyService;
import rw.ac.auca.realestate.util.ValidationUtil;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class PropertyServiceImpl extends UnicastRemoteObject implements IPropertyService {

    private final IPropertyDAO propertyDAO;

    public PropertyServiceImpl(IPropertyDAO propertyDAO) throws RemoteException {
        super();
        this.propertyDAO = propertyDAO;
    }

    @Override
    public List<Property> getAllProperties() throws RemoteException {
        try {
            return propertyDAO.findAll();
        } catch (Exception e) {
            System.err.println("[PropertyService] getAllProperties error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public Property getPropertyById(long id) throws RemoteException {
        return propertyDAO.findById(id).orElse(null);
    }

    @Override
    public List<Property> searchProperties(String city, String type) throws RemoteException {
        try {
            return propertyDAO.findByCityAndType(city, type);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    @Override
    public boolean addProperty(Property p) throws RemoteException {
        // TV5 — Required fields
        if (!ValidationUtil.isPresent(p.getAddress()))      { log("addProperty: address required");      return false; }
        if (!ValidationUtil.isPresent(p.getCity()))         { log("addProperty: city required");         return false; }
        if (!ValidationUtil.isPresent(p.getPropertyType())) { log("addProperty: propertyType required"); return false; }
        if (p.getListedDate() == null)                      { log("addProperty: listedDate required");   return false; }
        if (p.getAreaM2() == null)                          { log("addProperty: areaM2 required");       return false; }

        // BV2 — Minimum area
        if (p.getAreaM2() < 10.0) {
            log("addProperty: area " + p.getAreaM2() + " < 10 m²");
            return false;
        }

        return propertyDAO.save(p);
    }

    @Override
    public boolean updateProperty(Property p) throws RemoteException {
        if (p.getId() == null) return false;
        if (!ValidationUtil.isPresent(p.getAddress())) return false;
        if (p.getAreaM2() != null && p.getAreaM2() < 10.0) return false;
        return propertyDAO.update(p);
    }

    @Override
    public boolean deleteProperty(long id) throws RemoteException {
        return propertyDAO.delete(id);
    }

    @Override
    public List<Property> getPropertiesByStatus(String status) throws RemoteException {
        return propertyDAO.findByStatus(status);
    }

    @Override
    public int getPropertyCount() throws RemoteException {
        return propertyDAO.count();
    }

    private void log(String msg) {
        System.out.println("[PropertyService] " + msg);
    }
}
