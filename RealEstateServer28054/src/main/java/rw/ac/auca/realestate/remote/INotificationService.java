package rw.ac.auca.realestate.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface INotificationService extends Remote {
    void sendOTPNotification(String username, String otp) throws RemoteException;
    void sendPriceAlert(long propertyId, double price) throws RemoteException;
    void sendSystemAlert(String message) throws RemoteException;
}
