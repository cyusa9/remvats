package rw.ac.auca.realestate.remote;

import rw.ac.auca.realestate.entity.MarketTrend;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IMarketTrendService extends Remote {
    List<MarketTrend> getAllTrends() throws RemoteException;
    List<MarketTrend> getTrendsByCityAndYear(String city, int year) throws RemoteException;
    List<MarketTrend> getTrendsByPropertyType(String propertyType) throws RemoteException;
    boolean addTrend(MarketTrend trend) throws RemoteException;
}
