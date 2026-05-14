package rw.ac.auca.realestate.remote;

import rw.ac.auca.realestate.entity.User;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IUserService extends Remote {
    boolean login(String username, String password) throws RemoteException;
    String generateOTP(String username) throws RemoteException;
    boolean verifyOTP(String username, String otp) throws RemoteException;
    boolean addUser(User u, String callerRole) throws RemoteException;
    boolean updateUser(User u, String callerRole) throws RemoteException;
    boolean deactivateUser(long id, String callerRole) throws RemoteException;
    List<User> getAllUsers(String callerRole) throws RemoteException;
    User getUserByUsername(String username) throws RemoteException;
    boolean resetPassword(long userId, String newPassword, String callerRole) throws RemoteException;
}
