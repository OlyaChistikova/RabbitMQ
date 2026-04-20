package app;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import helpers.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProducerRabbit {
    private static final Logger log = LoggerFactory.getLogger(ProducerRabbit.class);
    private final ConnectionFactory factory;

    public ProducerRabbit() {
        this.factory = new ConnectionFactory();
        this.factory.setHost(RabbitConfig.HOST);
        this.factory.setUsername(RabbitConfig.USER);
        this.factory.setPassword(RabbitConfig.PASSWORD);
    }

    public void sendMessage(String exchange, String routingKey, String message) {
        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            channel.basicPublish(exchange, routingKey, null, message.getBytes("UTF-8"));
            log.info("Отправлено сообщение в Exchange: '{}', Key: '{}', Содержимое: '{}'",
                    exchange, routingKey, message);

        } catch (Exception e) {
            log.error("Ошибка при отправке сообщения в RabbitMQ", e);
            throw new RuntimeException(e);
        }
    }
}