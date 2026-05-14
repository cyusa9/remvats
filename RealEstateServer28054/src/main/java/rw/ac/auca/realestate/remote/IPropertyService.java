package rw.ac.auca.realestate.remote;

import rw.ac.auca.realestate.entity.Property;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IPropertyService extends Remote {
    List<Property> getAllProperties() throws RemoteException;
    Property getPropertyById(long id) throws RemoteException;
    List<Property> searchProperties(String city, String type) throws RemoteException;
    boolean addProperty(Property p) throws RemoteException;
    boolean updateProperty(Property p) throws RemoteException;
    boolean deleteProperty(long id) throws RemoteException;
    List<Property> getPropertiesByStatus(String status) throws RemoteException;
    int getPropertyCount() throws RemoteException;
}
