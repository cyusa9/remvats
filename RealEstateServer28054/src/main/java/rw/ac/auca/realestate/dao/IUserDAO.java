package rw.ac.auca.realestate.dao;

import rw.ac.auca.realestate.entity.User;
import java.util.List;
import java.util.Optional;

public interface IUserDAO {
    boolean save(User user);
    boolean update(User user);
    boolean deactivate(long id);
    Optional<User> findById(long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
}
