package rw.ac.auca.realestate.client;

import rw.ac.auca.realestate.remote.*;

import java.io.InputStream;
import java.rmi.Naming;
import java.util.Properties;

public class RMIClientFactory {

    private static String host;
    private static int port;

    private static IPropertyService propertyService;
    private static IValuationService valuationService;
    private static IUserService userService;
    private static IAgentService agentService;
    private static IMarketTrendService marketTrendService;

    static {
        try (InputStream is = RMIClientFactory.class
                .getResourceAsStream("/app.properties")) {
            Properties props = new Properties();
            props.load(is);
            host = props.getProperty("server.host", "localhost");
            port = Integer.parseInt(props.getProperty("server.port", "4500"));
        } catch (Exception e) {
            host = "localhost";
            port = 4500;
        }
    }

    private static String url(String serviceName) {
        return "rmi://" + host + ":" + port + "/" + serviceName;
    }

    public static IPropertyService getPropertyService() throws Exception {
        if (propertyService == null)
            propertyService = (IPropertyService) Naming.lookup(url("PropertyService"));
        return propertyService;
    }

    public static IValuationService getValuationService() throws Exception {
        if (valuationService == null)
            valuationService = (IValuationService) Naming.lookup(url("ValuationService"));
        return valuationService;
    }

    public static IUserService getUserService() throws Exception {
        if (userService == null)
            userService = (IUserService) Naming.lookup(url("UserService"));
        return userService;
    }

    public static IAgentService getAgentService() throws Exception {
        if (agentService == null)
            agentService = (IAgentService) Naming.lookup(url("AgentService"));
        return agentService;
    }

    // Reset cached stubs — call on connection error to force re-lookup
    public static void reset() {
        propertyService = null;
        valuationService = null;
        userService = null;
        agentService = null;
        marketTrendService = null;
    }

    public static IMarketTrendService getMarketTrendService() throws Exception {
        if (marketTrendService == null)
            marketTrendService = (IMarketTrendService) Naming.lookup(url("MarketTrendService"));
        return marketTrendService;
    }
}
