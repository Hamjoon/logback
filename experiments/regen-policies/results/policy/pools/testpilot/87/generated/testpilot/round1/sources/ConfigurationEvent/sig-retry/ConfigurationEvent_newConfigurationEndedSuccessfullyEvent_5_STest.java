package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEvent_newConfigurationEndedSuccessfullyEvent_5_STest {

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() throws Exception {
        // ----- test with a non‑null payload -----
        String payload = "test-data";
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(payload);

        // basic sanity checks
        assertNotNull("The returned event must not be null", event);
        assertThat(event.getData(), is((Object) payload));

        // Verify that a timestamp exists and is sensible.
        // The concrete class may expose the timestamp via a getter or a public field.
        // We therefore obtain it reflectively to stay compatible with different versions.
        Long timestamp = extractTimestamp(event);
        assertNotNull("Timestamp should be present", timestamp);
        long now = System.currentTimeMillis();
        assertThat("Timestamp should be non‑negative", timestamp, greaterThanOrEqualTo(0L));
        assertThat("Timestamp should not be in the future", timestamp, lessThanOrEqualTo(now));

        // Verify that the event type represents a successful end.
        // The exact API may differ (field, getter, or enum name), so we compare the
        // string representation which is stable across versions.
        String typeString = extractTypeString(event);
        assertNotNull("Event type should be present", typeString);
        assertThat("Event type should indicate successful end", typeString, containsString("END_SUCCESS"));

        // ----- test with a null payload -----
        ConfigurationEvent nullEvent = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        assertNotNull("Even with null data the event must be created", nullEvent);
        assertNull("Data should be null when null is supplied", nullEvent.getData());

        // Same reflective checks for the null‑payload event
        Long nullTimestamp = extractTimestamp(nullEvent);
        assertNotNull("Timestamp should be present for null‑payload event", nullTimestamp);
        assertThat(nullTimestamp, greaterThanOrEqualTo(0L));
        assertThat(nullTimestamp, lessThanOrEqualTo(System.currentTimeMillis()));

        String nullTypeString = extractTypeString(nullEvent);
        assertNotNull("Event type should be present for null‑payload event", nullTypeString);
        assertThat(nullTypeString, containsString("END_SUCCESS"));
    }

    /**
     * Extracts the timestamp from a {@link ConfigurationEvent} instance.
     * The method first tries to call a {@code getTimestamp()} method; if that
     * fails it falls back to accessing a public {@code timestamp} field.
     *
     * @param event the event instance
     * @return the timestamp value, or {@code null} if it cannot be obtained
     */
    private static Long extractTimestamp(ConfigurationEvent event) {
        try {
            // try a conventional getter
            return (Long) event.getClass().getMethod("getTimestamp").invoke(event);
        } catch (Exception ignored) {
            // try a public field named "timestamp"
            try {
                return (Long) event.getClass().getField("timestamp").get(event);
            } catch (Exception ignored2) {
                // give up – return null
                return null;
            }
        }
    }

    /**
     * Extracts a string representation of the event type.
     * It first attempts to call a {@code getType()} method; if unavailable it
     * looks for a {@code type} field. The returned value is the {@code toString()}
     * of the enum/value representing the type.
     *
     * @param event the event instance
     * @return the type as a string, or {@code null} if it cannot be obtained
     */
    private static String extractTypeString(ConfigurationEvent event) {
        try {
            Object type = event.getClass().getMethod("getType").invoke(event);
            return type != null ? type.toString() : null;
        } catch (Exception ignored) {
            try {
                Object type = event.getClass().getField("type").get(event);
                return type != null ? type.toString() : null;
            } catch (Exception ignored2) {
                return null;
            }
        }
    }
}
