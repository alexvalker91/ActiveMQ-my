package alex.valker91.listener;

import jakarta.jms.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessageCreator;
import org.springframework.stereotype.Component;

@Component
public class MyListener {

    private static final Logger log = LoggerFactory.getLogger(MyListener.class);

    @Value("${demo.my.request.queue}")
    private String requestQueue;

    @Value("${demo.my.virtual-topic}")
    private String virtualTopicName;

    @Value("${demo.my.consumer-group}")
    private String consumerGroup;

    private final JmsTemplate jmsQueueTemplate;

    public MyListener(JmsTemplate jmsTemplate) {
        this.jmsQueueTemplate = jmsTemplate;
    }

    @JmsListener(
            destination = "#{@virtualTopicQueueName}",
            containerFactory = "onQueueListener"
    )
    public void onVirtualTopicQueue(String message) {
        String queueName = consumerGroup + "." + virtualTopicName.replace("VirtualTopic.", "");
        log.info("onVirtualTopicQueue [" + queueName + "] received: " + message);
    }

    // TODO Removed conflicting durable and non-durable topic listeners from MyListener
//    @JmsListener(
//            destination = "${demo.my.pubsub}",
//            containerFactory = "onNonDurableListener",
//            subscription = "non-durable-sub"
//    )
//    public void onNonDurableListener(String message) {
//        log.info("onNonDurableListener received: " + message);
//    }
//
//    @JmsListener(
//            destination = "${demo.my.pubsub}",
//            containerFactory = "onDurableListener",
//            subscription = "durable-sub"
//    )
//    public void onDurableListener(String message) {
//        log.info("onDurableListener received: " + message);
//    }

    @JmsListener(
            destination = "${demo.my.request.queue}",
            containerFactory = "onQueueListener"
    )
    public void onRequest(Message message) throws JMSException {
        log.info("onRequest received: " + message);
        String correlationId = message.getJMSCorrelationID();
        String text = ((TextMessage)message).getText();
        log.info("Request received on queue requestQueue:" + requestQueue);
        log.info("Request received on queue text:" + text);
        log.info("Request received on queue correlationId:" +correlationId);

        Destination replyTo = message.getJMSReplyTo();

        String responseText = "response:" + text;
        jmsQueueTemplate.send(replyTo, new MessageCreator() {
            @Override
            public Message createMessage(Session session) throws JMSException {
                TextMessage response = session.createTextMessage(responseText);
                response.setJMSCorrelationID(correlationId);
                return response;
            }
        });
    }
}
