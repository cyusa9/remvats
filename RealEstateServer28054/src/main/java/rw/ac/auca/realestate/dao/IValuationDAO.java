package rw.ac.auca.realestate.dao;

import rw.ac.auca.realestate.entity.Valuation;
import java.util.List;
import java.util.Optional;

public interface IValuationDAO {
    boolean save(Valuation valuation);
    boolean update(Valuation valuation);
    boolean delete(long id);
    Optional<Valuation> findById(long id);
    List<Valuation> findAll();
    List<Valuation> findByPropertyId(long propertyId);
    List<Valuation> findByAgentId(long agentId);
    Optional<Valuation> findLatestByPropertyId(long propertyId);
    double getAveragePriceByCity(String city);
}
