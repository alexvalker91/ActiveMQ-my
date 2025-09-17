package alex.valker91.jms;

import jakarta.jms.Message;
import jakarta.jms.MessageConsumer;
import jakarta.jms.TemporaryQueue;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class MyPublisher {

    @Autowired
    @Qualifier("myJmsTemplate")
    private JmsTemplate jmsTemplate;

    @Autowired
    @Qualifier("tempQueueJmsTemplate")
    private JmsTemplate tempQueueJmsTemplate;

    @Value("${demo.my.pubsub}")
    private String myPubSub;

    public void publishMessage(String message) {
        jmsTemplate.convertAndSend(myPubSub, message);
    }

    public String publishAndReceiveMessage(String message) {
        return tempQueueJmsTemplate.execute(session -> {
            TemporaryQueue tempQueue = session.createTemporaryQueue();

            TextMessage textMessage = session.createTextMessage(message);

            textMessage.setJMSReplyTo(tempQueue);
            textMessage.setJMSCorrelationID("myCorrelationID_123");

            tempQueueJmsTemplate.convertAndSend(myPubSub, textMessage);

            MessageConsumer consumer = session.createConsumer(tempQueue);
            Message reply = consumer.receive(5000);

            return reply instanceof TextMessage ? ((TextMessage) reply).getText() : "No response";
        });
    }
}
