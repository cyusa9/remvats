package rw.ac.auca.realestate.dao;

import rw.ac.auca.realestate.entity.Agent;
import java.util.List;
import java.util.Optional;

public interface IAgentDAO {
    boolean save(Agent agent);
    boolean update(Agent agent);
    boolean delete(long id);
    Optional<Agent> findById(long id);
    List<Agent> findAll();
    List<Agent> findBySpecialisation(String specialisation);
    boolean assignToProperty(long agentId, long propertyId);
    List<Agent> findTopByValuationCount(int limit);
    Optional<Agent> findByEmail(String email);
    Optional<Agent> findByLicense(String license);
}
