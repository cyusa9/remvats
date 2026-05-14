package rw.ac.auca.realestate.controller;

import rw.ac.auca.realestate.client.CurrentSession;
import rw.ac.auca.realestate.client.RMIClientFactory;
import rw.ac.auca.realestate.entity.Agent;

import javax.swing.*;
import java.util.Collections;
import java.util.List;

public class AgentController {

    /** Passes the current session role to every mutating RMI call for server-side RBAC. */
    private String callerRole() { return CurrentSession.getInstance().getRole(); }

    public List<Agent> loadAll() {
        try {
            return RMIClientFactory.getAgentService().getAllAgents();
        } catch (Exception e) {
            showError("Could not load agents: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public Agent findById(long id) {
        try {
            return RMIClientFactory.getAgentService().getAgentById(id);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean add(Agent agent) {
        try {
            boolean ok = RMIClientFactory.getAgentService().addAgent(agent, callerRole());
            if (ok) showInfo("Agent saved successfully.");
            else    showError("Save failed. Check validation rules or permissions.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    public boolean update(Agent agent) {
        try {
            boolean ok = RMIClientFactory.getAgentService().updateAgent(agent, callerRole());
            if (ok) showInfo("Agent updated successfully.");
            else    showError("Update failed.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    public boolean assignToProperty(long agentId, long propertyId) {
        try {
            boolean ok = RMIClientFactory.getAgentService().assignAgentToProperty(agentId, propertyId, callerRole());
            if (ok) showInfo("Agent assigned to property.");
            else    showError("Assignment failed.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    public boolean deactivate(long id) {
        try {
            boolean ok = RMIClientFactory.getAgentService().deactivateAgent(id, callerRole());
            if (ok) showInfo("Agent deactivated.");
            else    showError("Deactivation failed.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
