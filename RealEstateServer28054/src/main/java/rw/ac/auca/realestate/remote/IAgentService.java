package rw.ac.auca.realestate.remote;

import rw.ac.auca.realestate.entity.Agent;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IAgentService extends Remote {
    List<Agent> getAllAgents() throws RemoteException;
    Agent getAgentById(long id) throws RemoteException;
    boolean addAgent(Agent a, String callerRole) throws RemoteException;
    boolean updateAgent(Agent a, String callerRole) throws RemoteException;
    boolean deactivateAgent(long id, String callerRole) throws RemoteException;
    boolean assignAgentToProperty(long agentId, long propertyId, String callerRole) throws RemoteException;
    List<Agent> getAgentsBySpecialisation(String spec) throws RemoteException;
    List<Agent> getTopAgents(int limit) throws RemoteException;
}
