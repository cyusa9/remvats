package rw.ac.auca.realestate.service;

import rw.ac.auca.realestate.dao.IAgentDAO;
import rw.ac.auca.realestate.dao.IPropertyDAO;
import rw.ac.auca.realestate.entity.Agent;
import rw.ac.auca.realestate.remote.IAgentService;
import rw.ac.auca.realestate.util.ValidationUtil;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class AgentServiceImpl extends UnicastRemoteObject implements IAgentService {

    private final IAgentDAO agentDAO;
    private final IPropertyDAO propertyDAO;

    public AgentServiceImpl(IAgentDAO agentDAO, IPropertyDAO propertyDAO) throws RemoteException {
        super();
        this.agentDAO = agentDAO;
        this.propertyDAO = propertyDAO;
    }

    @Override
    public List<Agent> getAllAgents() throws RemoteException {
        try { return agentDAO.findAll(); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    @Override
    public Agent getAgentById(long id) throws RemoteException {
        return agentDAO.findById(id).orElse(null);
    }

    @Override
    public boolean addAgent(Agent a, String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can create agents
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[AgentService] RBAC: addAgent denied for role=" + callerRole);
            return false;
        }
        if (!ValidationUtil.isPresent(a.getFullName())) return false;
        if (!ValidationUtil.isPresent(a.getEmail()))    return false;
        if (!ValidationUtil.isValidEmail(a.getEmail())) return false;
        if (a.getLicenseNumber() != null && !ValidationUtil.isValidLicense(a.getLicenseNumber())) return false;
        if (agentDAO.findByEmail(a.getEmail()).isPresent()) return false;
        return agentDAO.save(a);
    }

    @Override
    public boolean updateAgent(Agent a, String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can update agents
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[AgentService] RBAC: updateAgent denied for role=" + callerRole);
            return false;
        }
        if (a.getId() == null) return false;
        if (!ValidationUtil.isValidEmail(a.getEmail())) return false;
        Agent existing = agentDAO.findById(a.getId()).orElse(null);
        if (existing != null) a.setLicenseNumber(existing.getLicenseNumber());
        return agentDAO.update(a);
    }

    @Override
    public boolean deactivateAgent(long id, String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can deactivate agents
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[AgentService] RBAC: deactivateAgent denied for role=" + callerRole);
            return false;
        }
        return agentDAO.delete(id);
    }

    @Override
    public boolean assignAgentToProperty(long agentId, long propertyId, String callerRole) throws RemoteException {
        // RBAC Level 1 — only ADMIN can assign agents
        if (!"ADMIN".equals(callerRole)) {
            System.err.println("[AgentService] RBAC: assignAgentToProperty denied for role=" + callerRole);
            return false;
        }
        return agentDAO.assignToProperty(agentId, propertyId);
    }

    @Override
    public List<Agent> getAgentsBySpecialisation(String spec) throws RemoteException {
        return agentDAO.findBySpecialisation(spec);
    }

    @Override
    public List<Agent> getTopAgents(int limit) throws RemoteException {
        return agentDAO.findTopByValuationCount(limit);
    }
}
