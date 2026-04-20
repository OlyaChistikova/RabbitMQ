package tests;

import app.ConsumerRabbit;
import app.ProducerRabbit;
import helpers.RabbitConfig;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;

public class ExchangeLogsTest extends BaseTest{

    @Test
    public void testSendAndReceive(){
        ConsumerRabbit errorConsumer = new ConsumerRabbit(RabbitConfig.ERROR_QUEUE);
        ConsumerRabbit infoConsumer = new ConsumerRabbit(RabbitConfig.INFO_QUEUE);
        errorConsumer.startListening();
        infoConsumer.startListening();

        String errBody = "CRITICAL_FAILURE";
        String infoBody = "INFO_OK";

        ProducerRabbit producer = new ProducerRabbit();
        producer.sendMessage(RabbitConfig.LOGS_EXCHANGE, RabbitConfig.KEY_ERROR, errBody);
        producer.sendMessage(RabbitConfig.LOGS_EXCHANGE, RabbitConfig.KEY_INFO, infoBody);

        // Проверяем доставку в error_logs
        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            Assert.assertFalse(errorConsumer.receivedMessages.isEmpty(), "Очередь ошибок пуста!");
            Assert.assertTrue(errorConsumer.receivedMessages.contains("CRITICAL_FAILURE"),
                    "Сообщение 'CRITICAL_FAILURE' не найдено в списке полученных!");

            Assert.assertFalse(errorConsumer.receivedMessages.contains("INFO_OK"),
                    "Ошибка! Инфо-лог попал в очередь ошибок.");
        });

        // Проверяем доставку в info_logs
        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            Assert.assertFalse(infoConsumer.receivedMessages.isEmpty(), "Очередь ошибок пуста!");
            Assert.assertTrue(infoConsumer.receivedMessages.contains("INFO_OK"),
                    "Сообщение 'INFO_OK' не найдено в списке полученных!");

            Assert.assertFalse(infoConsumer.receivedMessages.contains("CRITICAL_FAILURE"),
                    "Ошибка! Инфо-лог попал в очередь ошибок.");
        });

        errorConsumer.shutdown();
        infoConsumer.shutdown();
    }
}
