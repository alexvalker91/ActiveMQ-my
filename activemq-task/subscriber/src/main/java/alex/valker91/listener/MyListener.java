package alex.valker91.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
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
}
