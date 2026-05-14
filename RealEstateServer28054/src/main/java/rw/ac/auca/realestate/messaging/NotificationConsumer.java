package rw.ac.auca.realestate.messaging;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;

public class NotificationConsumer implements Runnable {

    private static final String BROKER_HOST = System.getenv().getOrDefault("ACTIVEMQ_HOST", "localhost");
    private static final String BROKER_FULL = "tcp://" + BROKER_HOST + ":61616";

    // Queues this consumer listens to
    private static final String[] QUEUES = {
        "otp.queue",
        "price.alert.queue",
        "system.alerts.queue"
    };

    @Override
    public void run() {
        try {
            ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_FULL);
            Connection connection = factory.createConnection();
            connection.start();
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

            for (String queueName : QUEUES) {
                Destination destination = session.createQueue(queueName);
                MessageConsumer consumer = session.createConsumer(destination);

                // Each queue gets its own async listener
                final String q = queueName;
                consumer.setMessageListener(message -> {
                    if (message instanceof TextMessage) {
                        try {
                            String text = ((TextMessage) message).getText();
                            handleMessage(q, text);
                        } catch (JMSException e) {
                            System.err.println("[Consumer] Message read error: " + e.getMessage());
                        }
                    }
                });
            }

            System.out.println("[ActiveMQ] Consumer listening on: otp.queue, price.alert.queue, system.alerts.queue");

            // Keep alive indefinitely (daemon thread — JVM exits when main exits)
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("[ActiveMQ] Consumer failed to start: " + e.getMessage());
        }
    }

    /**
     * Simulates email/SMS delivery by logging to console.
     * In production, replace with JavaMail or Twilio API call.
     */
    private void handleMessage(String queue, String message) {
        String timestamp = java.time.LocalDateTime.now().toString();
        switch (queue) {
            case "otp.queue" ->
                System.out.println("[NOTIFICATION " + timestamp + "] Simulated EMAIL: " + message);
            case "price.alert.queue" ->
                System.out.println("[ALERT " + timestamp + "] Simulated SMS: " + message);
            default ->
                System.out.println("[SYSTEM " + timestamp + "] Broadcast: " + message);
        }
    }
}
