package alex.valker91.config;

import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;

@Configuration
@EnableJms
public class JmsConfig {

    @Value("${spring.activemq.broker-url}")
    private String brokerUrl;

    @Value("${spring.activemq.user}")
    private String brokerUsername;

    @Value("${spring.activemq.password}")
    private String brokerPassword;

    @Value("${demo.durableClientId}")
    private String durableClientId;

    @Value("${demo.my.virtual-topic}")
    private String virtualTopicName;

    @Value("${demo.my.consumer-group}")
    private String consumerGroup;

    @Value("${demo.my.concurrency:2}")
    private String concurrency;

    @Bean(name = "virtualTopicQueueName")
    public String virtualTopicQueueName() {
        String normalizedGroup = consumerGroup.startsWith("Consumer.") ? consumerGroup : ("Consumer." + consumerGroup);
        String vt = virtualTopicName.startsWith("VirtualTopic.") ? virtualTopicName : ("VirtualTopic." + virtualTopicName);
        return normalizedGroup + "." + vt;
    }

    @Bean
    public ActiveMQConnectionFactory connectionFactory() {
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory();
        connectionFactory.setBrokerURL(brokerUrl);
        connectionFactory.setPassword(brokerPassword);
        connectionFactory.setUserName(brokerUsername);
        return connectionFactory;
    }

    @Bean(name = "onNonDurableListener")
    public DefaultJmsListenerContainerFactory topicListenerContainerFactory(ConnectionFactory connectionFactory) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setPubSubDomain(true);
        factory.setSubscriptionDurable(false);
        return factory;
    }

    @Bean(name = "onDurableListener")
    public DefaultJmsListenerContainerFactory durableTopicListenerContainerFactory(ConnectionFactory connectionFactory) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setPubSubDomain(true);
        factory.setClientId(durableClientId);
        factory.setSubscriptionDurable(true);
        return factory;
    }

    @Bean(name = "onQueueListener")
    public DefaultJmsListenerContainerFactory queueListenerContainerFactory(ConnectionFactory connectionFactory) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setPubSubDomain(false);
        factory.setConcurrency(concurrency);
        return factory;
    }
}
