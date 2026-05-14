package rw.ac.auca.realestate.service;

import rw.ac.auca.realestate.dao.IUserDAO;
import rw.ac.auca.realestate.entity.User;
import rw.ac.auca.realestate.remote.INotificationService;
import rw.ac.auca.realestate.remote.IUserService;
import rw.ac.auca.realestate.util.BCryptUtil;
import rw.ac.auca.realestate.util.OTPGenerator;
import rw.ac.auca.realestate.util.ValidationUtil;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserServiceImpl extends UnicastRemoteObject implements IUserService {

    private final IUserDAO userDAO;
    private final INotificationService notifService;

    public UserServiceImpl(IUserDAO userDAO, INotificationService notifService) throws RemoteException {
        super();
        this.userDAO = userDAO;
        this.notifService = notifService;
    }

    @Override
    public boolean login(String username, String password) throws RemoteException {
        if (!ValidationUtil.isPresent(username) || !ValidationUtil.isPresent(password)) return false;
        User user = userDAO.findByUsername(username).orElse(null);
        if (user == null) return false;
        if (!user.getActive()) return false;
        return BCryptUtil.verify(password, user.getPasswordHash());
    }

    @Override
    public String generateOTP(String username) throws RemoteException {
        User user = userDAO.findByUsername(username).orElse(null);
        if (user == null) return null;

        String otp = OTPGenerator.generate();
        user.setOtpCode(otp);
        // TV4 — OTP expires in 5 minutes
        user.setOtpExpiresAt(LocalDateTime.now().plusMinutes(5));
        userDAO.update(user);

        // Dispatch via ActiveMQ (non-blocking — failure is logged, not thrown)
        try {
            notifService.sendOTPNotification(username, otp);
        } catch (Exception e) {
            System.err.println("[UserService] OTP notification failed: " + e.getMessage());
        }
        return otp;  // returned so client can display in dialog (simulation)
    }

    @Override
    public boolean verifyOTP(String username, String otp) throws RemoteException {
        if (!ValidationUtil.isPresent(otp) || otp.length() != 6) return false;
        User user = userDAO.findByUsername(username).orElse(null);
        if (user == null) return false;
        if (user.getOtpCode() == null) return false;

        // TV4 — Check expiry
        if (user.getOtpExpiresAt() == null || LocalDateTime.now().isAfter(user.getOtpExpiresAt())) {
            return false;
        }
        if (!user.getOtpCode().equals(otp)) return false;

        // Success — clear OTP, mark verified
        user.setOtpCode(null);
        user.setOtpExpiresAt(null);
        user.setVerified(true);
        userDAO.update(user);
        return true;
    }

    @Override
    public boolean addUser(User u, String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can create users
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[UserService] RBAC: addUser denied for role=" + callerRole);
            return false;
        }
        // TV5 — Required fields
        if (!ValidationUtil.isPresent(u.getUsername())) return false;
        if (!ValidationUtil.isPresent(u.getPasswordHash())) return false;
        if (!ValidationUtil.isPresent(u.getRole())) return false;

        // TV3 — Password strength (passwordHash field contains raw password at creation time)
        if (!ValidationUtil.isValidPassword(u.getPasswordHash())) return false;

        // Hash before storing
        u.setPasswordHash(BCryptUtil.hash(u.getPasswordHash()));
        return userDAO.save(u);
    }

    @Override
    public boolean updateUser(User u, String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can update users
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[UserService] RBAC: updateUser denied for role=" + callerRole);
            return false;
        }
        if (u.getId() == null) return false;
        if (u.getPasswordHash() != null && !u.getPasswordHash().startsWith("$2a$")) {
            if (!ValidationUtil.isValidPassword(u.getPasswordHash())) return false;
            u.setPasswordHash(BCryptUtil.hash(u.getPasswordHash()));
        }
        return userDAO.update(u);
    }

    @Override
    public boolean deactivateUser(long id, String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can deactivate users
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[UserService] RBAC: deactivateUser denied for role=" + callerRole);
            return false;
        }
        return userDAO.deactivate(id);
    }

    @Override
    public boolean resetPassword(long userId, String newPassword, String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can reset passwords
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[UserService] RBAC: resetPassword denied for role=" + callerRole);
            return false;
        }
        if (!ValidationUtil.isValidPassword(newPassword)) return false;
        User user = userDAO.findById(userId).orElse(null);
        if (user == null) return false;
        user.setPasswordHash(BCryptUtil.hash(newPassword));
        return userDAO.update(user);
    }

    @Override
    public List<User> getAllUsers(String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can list all users
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[UserService] RBAC: getAllUsers denied for role=" + callerRole);
            return new ArrayList<>();
        }
        try {
            List<User> users = userDAO.findAll();
            users.forEach(u -> u.setPasswordHash("[PROTECTED]"));
            return users;
        } catch (Exception e) { return new ArrayList<>(); }
    }

    @Override
    public User getUserByUsername(String username) throws RemoteException {
        User u = userDAO.findByUsername(username).orElse(null);
        if (u != null) u.setPasswordHash("[PROTECTED]");
        return u;
    }
}
