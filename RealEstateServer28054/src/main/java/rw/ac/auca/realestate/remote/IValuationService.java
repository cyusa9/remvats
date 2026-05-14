package rw.ac.auca.realestate.remote;

import rw.ac.auca.realestate.entity.Valuation;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IValuationService extends Remote {
    boolean addValuation(Valuation v) throws RemoteException;
    boolean updateValuation(Valuation v) throws RemoteException;
    boolean deleteValuation(long id) throws RemoteException;
    List<Valuation> getAllValuations() throws RemoteException;
    List<Valuation> getValuationsByProperty(long propertyId) throws RemoteException;
    List<Valuation> getValuationsByAgent(long agentId) throws RemoteException;
    Valuation getLatestValuation(long propertyId) throws RemoteException;
    double getAveragePriceByCity(String city) throws RemoteException;
    byte[] exportValuationReportPDF(long propertyId) throws RemoteException;
    byte[] exportAllValuationsCSV() throws RemoteException;
}
