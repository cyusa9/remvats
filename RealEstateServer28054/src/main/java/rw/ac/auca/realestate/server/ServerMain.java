package rw.ac.auca.realestate.server;

import rw.ac.auca.realestate.dao.*;
import rw.ac.auca.realestate.messaging.NotificationConsumer;
import rw.ac.auca.realestate.messaging.NotificationProducer;
import rw.ac.auca.realestate.remote.*;
import rw.ac.auca.realestate.service.*;
import rw.ac.auca.realestate.util.DataSeeder;import rw.ac.auca.realestate.util.HibernateUtil;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerMain {

    private static final int RMI_PORT = 4500;

    public static void main(String[] args) {
        try {
            System.out.println("[REMVATS] Starting server...");

            // 1. Required for RMI hostname resolution (configurable for Docker)
            String rmiHost = System.getenv().getOrDefault("RMI_HOST", "localhost");
            System.setProperty("java.rmi.server.hostname", rmiHost);
            System.out.println("[REMVATS] RMI Hostname set to: " + rmiHost);

            // 2. Initialize Hibernate — creates/updates tables
            HibernateUtil.getSessionFactory();
            System.out.println("[REMVATS] Database connected.");

            // 3. Seed initial data if DB is empty
            DataSeeder.seedIfEmpty();

            // 4. Instantiate DAO layer
            IPropertyDAO propertyDAO   = new PropertyDAOImpl();
            IValuationDAO valuationDAO = new ValuationDAOImpl();
            IAgentDAO agentDAO         = new AgentDAOImpl();
            IUserDAO userDAO           = new UserDAOImpl();
            IMarketTrendDAO trendDAO   = new MarketTrendDAOImpl();

            // 5. Instantiate messaging (ActiveMQ)
            NotificationProducer producer = new NotificationProducer();

            // 6. Instantiate service layer
            INotificationService notifService = new NotificationServiceImpl(producer);
            IPropertyService propertyService   = new PropertyServiceImpl(propertyDAO);
            IValuationService valuationService = new ValuationServiceImpl(valuationDAO, propertyDAO, agentDAO, notifService);
            IUserService userService           = new UserServiceImpl(userDAO, notifService);
            IAgentService agentService         = new AgentServiceImpl(agentDAO, propertyDAO);
            IMarketTrendService trendService   = new MarketTrendServiceImpl(trendDAO);

            // 7. Create RMI registry
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            System.out.println("[REMVATS] RMI registry created on port " + RMI_PORT);

            // 8. Bind all services
            registry.rebind("PropertyService",     propertyService);
            registry.rebind("ValuationService",    valuationService);
            registry.rebind("UserService",         userService);
            registry.rebind("AgentService",        agentService);
            registry.rebind("NotificationService", notifService);
            registry.rebind("MarketTrendService",  trendService);
            System.out.println("[REMVATS] All services bound.");

            // 9. Start ActiveMQ consumer in daemon thread
            Thread consumerThread = new Thread(new NotificationConsumer(), "NotifConsumer");
            consumerThread.setDaemon(true);
            consumerThread.start();
            System.out.println("[REMVATS] Notification consumer started.");

            System.out.println("[REMVATS] Server ready on port " + RMI_PORT);
            System.out.println("[REMVATS] Waiting for client connections...");

            // 10. Keep server alive
            Thread.currentThread().join();

        } catch (InterruptedException e) {
            System.out.println("[REMVATS] Server interrupted. Shutting down.");
            HibernateUtil.shutdown();
        } catch (Exception e) {
            System.err.println("[REMVATS] Startup failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
