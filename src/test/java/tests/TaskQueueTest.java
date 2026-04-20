package tests;

import app.ConsumerRabbit;
import app.ProducerRabbit;
import helpers.RabbitConfig;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;

public class TaskQueueTest extends BaseTest{

    @Test(description = "Проверка отправки и получения из task_queue")
    void testSendAndReceive() {
        ProducerRabbit producer = new ProducerRabbit();
        ConsumerRabbit consumer = new ConsumerRabbit(RabbitConfig.TASK_QUEUE);
        consumer.startListening();

        String expectedMessage = "Test Task";

        producer.sendMessage("", RabbitConfig.TASK_QUEUE, expectedMessage);

        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            Assert.assertFalse(consumer.receivedMessages.isEmpty(), "Сообщение еще не получено");
            Assert.assertTrue(consumer.receivedMessages.contains(expectedMessage));
        });
        consumer.shutdown();
    }
}
