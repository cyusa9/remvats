package rw.ac.auca.realestate.service;

import rw.ac.auca.realestate.messaging.NotificationProducer;
import rw.ac.auca.realestate.remote.INotificationService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class NotificationServiceImpl extends UnicastRemoteObject implements INotificationService {

    private final NotificationProducer producer;

    public NotificationServiceImpl(NotificationProducer producer) throws RemoteException {
        super();
        this.producer = producer;
    }

    @Override
    public void sendOTPNotification(String username, String otp) throws RemoteException {
        producer.send("otp.queue", "OTP for " + username + ": " + otp);
    }

    @Override
    public void sendPriceAlert(long propertyId, double price) throws RemoteException {
        producer.send("price.alert.queue",
            "Price update for property " + propertyId + ": RWF " + String.format("%.0f", price));
    }

    @Override
    public void sendSystemAlert(String message) throws RemoteException {
        producer.send("system.alerts.queue", message);
    }
}
