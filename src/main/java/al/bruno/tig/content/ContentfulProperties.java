package al.bruno.tig.content;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("contentful")
public record ContentfulProperties(
        String spaceId,
        String deliveryToken,
        String environment,
        Duration refreshInterval,
        String endpoint
) {
    public boolean isConfigured() {
        return hasText(spaceId) && hasText(deliveryToken);
    }

    public boolean hasEndpoint() {
        return hasText(endpoint);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
