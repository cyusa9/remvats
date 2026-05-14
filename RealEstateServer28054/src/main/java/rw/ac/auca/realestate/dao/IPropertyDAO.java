package rw.ac.auca.realestate.dao;

import rw.ac.auca.realestate.entity.Property;
import java.util.List;
import java.util.Optional;

public interface IPropertyDAO {
    boolean save(Property property);
    boolean update(Property property);
    boolean delete(long id);          // soft delete: sets status = DELETED
    Optional<Property> findById(long id);
    List<Property> findAll();
    List<Property> findByCity(String city);
    List<Property> findByType(String propertyType);
    List<Property> findByCityAndType(String city, String propertyType);
    List<Property> findByStatus(String status);
    int count();
}
