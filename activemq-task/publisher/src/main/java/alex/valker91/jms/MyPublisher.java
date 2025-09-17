package alex.valker91.jms;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.jms.Destination;
import jakarta.jms.Message;
import jakarta.jms.MessageConsumer;
import jakarta.jms.MessageProducer;
import jakarta.jms.TemporaryQueue;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MyPublisher {

    @Autowired
    @Qualifier("myJmsTemplate")
    private JmsTemplate jmsTemplate;

    @Autowired
    @Qualifier("queueJmsTemplate")
    private JmsTemplate queueJmsTemplate;

    @Value("${demo.my.pubsub}")
    private String myPubSub;

    @Value("${demo.my.request.queue}")
    private String requestQueue;

    @Value("${demo.my.virtual-topic}")
    private String virtualTopicName;

    public void publishVirtualMessage(String message) {
        jmsTemplate.convertAndSend(virtualTopicName, message);
    }

    public void publishMessage(String message) {
        jmsTemplate.convertAndSend(myPubSub, message);
    }

    public String requestReply(String message, long timeoutMs) {
        String correlationId = UUID.randomUUID().toString();
        return queueJmsTemplate.execute(session -> {
            TemporaryQueue tempReplyQueue = session.createTemporaryQueue();

            TextMessage requestMessage = session.createTextMessage(message);
            requestMessage.setJMSCorrelationID(correlationId);
            requestMessage.setJMSReplyTo(tempReplyQueue);

            Destination requestDestination = session.createQueue(requestQueue);
            MessageProducer producer = session.createProducer(requestDestination);
            producer.send(requestMessage);
            MessageConsumer consumer = session.createConsumer(tempReplyQueue, "JMSCorrelationID='" + correlationId + "'");
            try {
                Message reply = consumer.receive(timeoutMs);
                if (reply == null) {
                    return "Timed out waiting for reply";
                }
                if (reply instanceof TextMessage textReply) {
                    return textReply.getText();
                }
                return reply.getBody(String.class);
            } finally {
                producer.close();
                consumer.close();
                tempReplyQueue.delete();
            }
        }, true);
    }
}
