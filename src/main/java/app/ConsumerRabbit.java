package app;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;
import helpers.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeoutException;

public class ConsumerRabbit {
    private static final Logger log = LoggerFactory.getLogger(ConsumerRabbit.class);

    private final String queueName;
    private Connection connection;
    private Channel channel;

    public final List<String> receivedMessages = new CopyOnWriteArrayList<>();

    public ConsumerRabbit(String queueName) {
        this.queueName = queueName;
    }

    public void startListening() {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(RabbitConfig.HOST);
        factory.setUsername(RabbitConfig.USER);
        factory.setPassword(RabbitConfig.PASSWORD);

        try {
            this.connection = factory.newConnection();
            this.channel = connection.createChannel();

            channel.queueDeclare(queueName, true, false, false, null);

            DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                String message = new String(delivery.getBody(), "UTF-8");
                receivedMessages.add(message);
                log.info(" [x] Сообщение извлечено из {}: {}", queueName, message);
            };

            channel.basicConsume(queueName, true, deliverCallback, consumerTag -> {});
            log.info(" [*] Consumer успешно запущен для очереди: {}", queueName);

        } catch (IOException | TimeoutException e) {
            log.error("Критическая ошибка при запуске Consumer для {}", queueName, e);
            throw new RuntimeException("Не удалось запустить Consumer", e);
        }
    }

    // метод для закрытия читателей
    public void shutdown() {
        try {
            if (channel != null && channel.isOpen()) channel.close();
            if (connection != null && connection.isOpen()) connection.close();
            log.info(" [!] Соединение для Consumer {} закрыто", queueName);
        } catch (IOException | TimeoutException e) {
            log.warn("Ошибка при закрытии ресурсов Consumer: {}", e.getMessage());
        }
    }
}