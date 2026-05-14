package rw.ac.auca.realestate.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rw.ac.auca.realestate.dao.IUserDAO;
import rw.ac.auca.realestate.entity.User;
import rw.ac.auca.realestate.remote.INotificationService;
import rw.ac.auca.realestate.util.BCryptUtil;

import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private IUserDAO userDAO;
    @Mock private INotificationService notifService;

    private UserServiceImpl service;

    @BeforeEach
    void setUp() throws RemoteException {
        service = new UserServiceImpl(userDAO, notifService);
    }

    // ── Login ────────────────────────────────────────────────────────────────

    @Test
    void login_validCredentials_returnsTrue() throws RemoteException {
        User u = activeUser("admin123");
        when(userDAO.findByUsername("admin")).thenReturn(Optional.of(u));

        assertTrue(service.login("admin", "admin123"));
    }

    @Test
    void login_wrongPassword_returnsFalse() throws RemoteException {
        User u = activeUser("admin123");
        when(userDAO.findByUsername("admin")).thenReturn(Optional.of(u));

        assertFalse(service.login("admin", "wrongpass"));
    }

    @Test
    void login_inactiveUser_returnsFalse() throws RemoteException {
        User u = activeUser("admin123");
        u.setActive(false);
        when(userDAO.findByUsername("admin")).thenReturn(Optional.of(u));

        assertFalse(service.login("admin", "admin123"));
    }

    @Test
    void login_unknownUsername_returnsFalse() throws RemoteException {
        when(userDAO.findByUsername("ghost")).thenReturn(Optional.empty());

        assertFalse(service.login("ghost", "anypass"));
    }

    // ── OTP ─────────────────────────────────────────────────────────────────

    @Test
    void generateOTP_validUser_returns6DigitString() throws RemoteException {
        User u = activeUser("admin123");
        when(userDAO.findByUsername("admin")).thenReturn(Optional.of(u));
        when(userDAO.update(any())).thenReturn(true);

        String otp = service.generateOTP("admin");

        assertNotNull(otp);
        assertEquals(6, otp.length());
        assertTrue(otp.chars().allMatch(Character::isDigit));
    }

    @Test
    void generateOTP_unknownUser_returnsNull() throws RemoteException {
        when(userDAO.findByUsername("nobody")).thenReturn(Optional.empty());

        assertNull(service.generateOTP("nobody"));
    }

    // ── TV4: OTP expiry ──────────────────────────────────────────────────────

    @Test
    void verifyOTP_expiredOTP_returnsFalse() throws RemoteException {
        User u = activeUser("admin123");
        u.setOtpCode("123456");
        u.setOtpExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(userDAO.findByUsername("admin")).thenReturn(Optional.of(u));

        assertFalse(service.verifyOTP("admin", "123456"));
    }

    @Test
    void verifyOTP_wrongCode_returnsFalse() throws RemoteException {
        User u = activeUser("admin123");
        u.setOtpCode("123456");
        u.setOtpExpiresAt(LocalDateTime.now().plusMinutes(5));
        when(userDAO.findByUsername("admin")).thenReturn(Optional.of(u));

        assertFalse(service.verifyOTP("admin", "999999"));
    }

    @Test
    void verifyOTP_validCode_returnsTrue() throws RemoteException {
        User u = activeUser("admin123");
        u.setOtpCode("123456");
        u.setOtpExpiresAt(LocalDateTime.now().plusMinutes(5));
        when(userDAO.findByUsername("admin")).thenReturn(Optional.of(u));
        when(userDAO.update(any())).thenReturn(true);

        assertTrue(service.verifyOTP("admin", "123456"));
    }

    // ── RBAC: addUser requires ADMIN ─────────────────────────────────────────

    @Test
    void addUser_asAdmin_succeeds() throws RemoteException {
        when(userDAO.save(any())).thenReturn(true);
        User u = new User("newuser", "password1", "AGENT");
        assertTrue(service.addUser(u, "ADMIN"));
    }

    @Test
    void addUser_asAgent_denied() throws RemoteException {
        User u = new User("newuser", "password1", "AGENT");
        assertFalse(service.addUser(u, "AGENT"));
        verify(userDAO, never()).save(any());
    }

    @Test
    void getAllUsers_asAgent_returnsEmpty() throws RemoteException {
        assertTrue(service.getAllUsers("AGENT").isEmpty());
        verify(userDAO, never()).findAll();
    }

    // Helper
    private User activeUser(String plainPassword) {
        User u = new User("admin", BCryptUtil.hash(plainPassword), "ADMIN");
        u.setActive(true);
        u.setVerified(true);
        return u;
    }
}
