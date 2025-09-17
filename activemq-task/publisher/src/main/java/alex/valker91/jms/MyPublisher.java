package alex.valker91.jms;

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

    @Value("${demo.my.pubsub}")
    private String myPubSub;

    public void publishMessage(String message) {
        jmsTemplate.convertAndSend(myPubSub, message);
    }
}
