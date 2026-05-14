package rw.ac.auca.realestate.client;

import rw.ac.auca.realestate.entity.User;

/**
 * Singleton session context — holds the authenticated user for the lifetime
 * of the client session.  Controllers read role from here instead of passing
 * it as a loose String through the call stack.
 */
public class CurrentSession {

    private static CurrentSession instance;

    private User user;
    private String role;
    private String username;

    private CurrentSession() {}

    public static CurrentSession getInstance() {
        if (instance == null) instance = new CurrentSession();
        return instance;
    }

    /** Called once after successful OTP verification. */
    public void login(User user) {
        this.user     = user;
        this.role     = user != null ? user.getRole() : "GUEST";
        this.username = user != null ? user.getUsername() : "guest";
    }

    /** Called on logout — resets to guest state. */
    public void logout() {
        this.user     = null;
        this.role     = "GUEST";
        this.username = "guest";
        // Also reset RMI stubs so next login gets fresh connections
        RMIClientFactory.reset();
    }

    public User getUser()     { return user; }
    public String getRole()   { return role != null ? role : "GUEST"; }
    public String getUsername() { return username != null ? username : "guest"; }

    public boolean isAdmin()  { return "ADMIN".equals(role); }
    public boolean isAgent()  { return "AGENT".equals(role); }
    public boolean isGuest()  { return role == null || "GUEST".equals(role); }

    /** Returns the agent ID of the logged-in agent, or null if ADMIN/GUEST. */
    public Long getAgentId() {
        if (user != null && user.getAgent() != null) return user.getAgent().getId();
        return null;
    }
}
