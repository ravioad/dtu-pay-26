package messaging;

/**
 * Configuration utility for RabbitMQ connection settings.
 * Reads the RabbitMQ host from:
 * 1. System property "rabbitmq.host" (set via -Drabbitmq.host=...)
 * 2. Environment variable "RABBITMQ_HOST"
 * 3. Defaults to "localhost" if neither is set
 */
public class RabbitMqConfig {
    private static final String SYSTEM_PROPERTY_KEY = "rabbitmq.host";
    private static final String ENV_VAR_KEY = "RABBITMQ_HOST";
    private static final String DEFAULT_HOST = "localhost";
    
    /**
     * Gets the configured RabbitMQ host.
     * @return The RabbitMQ hostname to use
     */
    public static String getHost() {
        String host = System.getProperty(SYSTEM_PROPERTY_KEY);
        if (host != null && !host.trim().isEmpty()) {
            return host.trim();
        }
        
        host = System.getenv(ENV_VAR_KEY);
        if (host != null && !host.trim().isEmpty()) {
            return host.trim();
        }
        
        return DEFAULT_HOST;
    }
}
