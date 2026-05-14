package rw.ac.auca.realestate.dao;

import rw.ac.auca.realestate.entity.MarketTrend;
import java.util.List;

public interface IMarketTrendDAO {
    boolean save(MarketTrend trend);
    boolean update(MarketTrend trend);
    boolean delete(long id);
    List<MarketTrend> findAll();
    List<MarketTrend> findByCityAndYear(String city, int year);
    List<MarketTrend> findByPropertyType(String propertyType);
}
