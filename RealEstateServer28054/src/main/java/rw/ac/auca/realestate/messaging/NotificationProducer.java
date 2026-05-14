package rw.ac.auca.realestate.messaging;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;

public class NotificationProducer {

    private static final String BROKER_HOST = System.getenv().getOrDefault("ACTIVEMQ_HOST", "localhost");
    private static final String BROKER_FULL = "tcp://" + BROKER_HOST + ":61616";

    private Connection connection;
    private Session session;

    public NotificationProducer() {
        try {
            ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_FULL);
            connection = factory.createConnection();
            connection.start();
            // AUTO_ACKNOWLEDGE: message marked consumed after delivery
            session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            System.out.println("[ActiveMQ] Producer connected to " + BROKER_FULL);
        } catch (Exception e) {
            System.err.println("[ActiveMQ] Producer connection failed: " + e.getMessage());
            System.err.println("[ActiveMQ] Notifications disabled — server continues.");
        }
    }

    /**
     * Sends a text message to the named queue.
     * Silent failure — notification is non-critical.
     */
    public void send(String queueName, String message) {
        if (session == null) {
            System.out.println("[ActiveMQ] (offline) would send to " + queueName + ": " + message);
            return;
        }
        try {
            Destination destination = session.createQueue(queueName);
            MessageProducer producer = session.createProducer(destination);
            producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);
            TextMessage textMessage = session.createTextMessage(message);
            textMessage.setStringProperty("queue", queueName);
            producer.send(textMessage);
            producer.close();
            System.out.println("[ActiveMQ] Sent to " + queueName + ": " + message);
        } catch (JMSException e) {
            System.err.println("[ActiveMQ] Send failed: " + e.getMessage());
        }
    }

    public void close() {
        try {
            if (session != null) session.close();
            if (connection != null) connection.close();
        } catch (JMSException e) {
            System.err.println("[ActiveMQ] Close error: " + e.getMessage());
        }
    }
}
