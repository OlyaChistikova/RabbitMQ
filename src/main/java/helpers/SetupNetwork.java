package helpers;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class SetupNetwork {
    private static final Logger log = LoggerFactory.getLogger(SetupNetwork.class);

    public static void setupExchangeAndQueue() {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(RabbitConfig.HOST);

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            // Создание Exchange
            channel.exchangeDeclare(RabbitConfig.LOGS_EXCHANGE, BuiltinExchangeType.DIRECT, true);

            // Создание очередей
            channel.queueDeclare(RabbitConfig.ERROR_QUEUE, true, false, false, null);
            channel.queueDeclare(RabbitConfig.INFO_QUEUE, true, false, false, null);
            channel.queueDeclare(RabbitConfig.TASK_QUEUE, true, false, false, null);

            // Привязка к logs
            channel.queueBind(RabbitConfig.ERROR_QUEUE, RabbitConfig.LOGS_EXCHANGE, RabbitConfig.KEY_ERROR);
            channel.queueBind(RabbitConfig.INFO_QUEUE, RabbitConfig.LOGS_EXCHANGE, RabbitConfig.KEY_INFO);

            log.info("Инфраструктура RabbitMQ успешно настроена.");
        } catch (IOException | TimeoutException e) {
            log.error("Критическая ошибка при настройке Exchange/Queues", e);
            throw new RuntimeException(e);
        }
    }

    public static void purgeQueue(){
        // метод очистки очереди от старых сообщений
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(RabbitConfig.HOST);
        try (Connection conn = factory.newConnection(); Channel ch = conn.createChannel()) {
            ch.queuePurge(RabbitConfig.ERROR_QUEUE);
            ch.queuePurge(RabbitConfig.INFO_QUEUE);
            log.info("Все тестовые очереди очищены от старых сообщений.");
        } catch (IOException | TimeoutException e) {
            log.error("Ошибка при очистке очередей", e);
            throw new RuntimeException(e);
        }
    }
}
