package rw.ac.auca.realestate.service;

import rw.ac.auca.realestate.dao.IMarketTrendDAO;
import rw.ac.auca.realestate.entity.MarketTrend;
import rw.ac.auca.realestate.remote.IMarketTrendService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class MarketTrendServiceImpl extends UnicastRemoteObject implements IMarketTrendService {

    private final IMarketTrendDAO trendDAO;

    public MarketTrendServiceImpl(IMarketTrendDAO trendDAO) throws RemoteException {
        super();
        this.trendDAO = trendDAO;
    }

    @Override
    public List<MarketTrend> getAllTrends() throws RemoteException {
        try { return trendDAO.findAll(); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    @Override
    public List<MarketTrend> getTrendsByCityAndYear(String city, int year) throws RemoteException {
        try { return trendDAO.findByCityAndYear(city, year); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    @Override
    public List<MarketTrend> getTrendsByPropertyType(String propertyType) throws RemoteException {
        try { return trendDAO.findByPropertyType(propertyType); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    @Override
    public boolean addTrend(MarketTrend trend) throws RemoteException {
        try { return trendDAO.save(trend); }
        catch (Exception e) { return false; }
    }
}
