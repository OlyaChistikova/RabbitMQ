package helpers;

public class RabbitConfig {
    public static final String HOST = "localhost";
    public static final String USER = "guest";
    public static final String PASSWORD = "guest";

    // Имена очередей и обменников
    public static final String TASK_QUEUE = "task_queue";
    public static final String LOGS_EXCHANGE = "logs";
    public static final String ERROR_QUEUE = "error_logs";
    public static final String INFO_QUEUE = "info_logs";

    // Ключи
    public static final String KEY_ERROR = "error";
    public static final String KEY_INFO = "info";
}
