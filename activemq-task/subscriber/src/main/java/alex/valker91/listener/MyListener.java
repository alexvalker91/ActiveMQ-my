package alex.valker91.listener;

import jakarta.jms.JMSException;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import org.apache.activemq.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class MyListener {

    private static final Logger log = LoggerFactory.getLogger(MyListener.class);

    @JmsListener(
            destination = "${demo.my.pubsub}",
            containerFactory = "onNonDurableListener",
            subscription = "non-durable-sub"
    )
    public void onNonDurableListener(String message) {
        log.info("onNonDurableListener received: " + message);
    }

    @JmsListener(
            destination = "${demo.my.pubsub}",
            containerFactory = "onDurableListener",
            subscription = "durable-sub"
    )
    public void onDurableListener(String message) {
        log.info("onDurableListener received: " + message);
    }


    @Autowired
    private JmsTemplate jmsTemplate;

    @JmsListener(
            destination = "${demo.my.pubsub}",
            containerFactory = "queueListenerFactory"
    )
    public void onRequestReceived(Message message, Session session) throws JMSException {
        String text = ((TextMessage) message).getText();
        log.info("Received request: " + text);

        TextMessage response = session.createTextMessage("Processed: " + text);

        response.setJMSCorrelationID(message.getJMSCorrelationID());
        response.setJMSReplyTo(message.getJMSReplyTo());

        MessageProducer producer = session.createProducer(message.getJMSReplyTo());
        producer.send(response);
    }
}
