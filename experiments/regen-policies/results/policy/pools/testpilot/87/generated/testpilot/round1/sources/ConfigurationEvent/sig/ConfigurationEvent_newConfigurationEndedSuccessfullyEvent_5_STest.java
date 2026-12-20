package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEvent_newConfigurationEndedSuccessfullyEvent_5_STest {

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        // ----- test with a non‑null payload -----
        String payload = "test-data";
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(payload);

        // basic sanity checks
        assertNotNull("The returned event must not be null", event);
        assertThat(event.getData(), is((Object) payload));
        assertThat(event.getType(), is(ConfigurationEvent.Type.END_SUCCESS));

        // timestamp should be a non‑negative value and not in the future
        long timestamp = event.getTimestamp();
        long now = System.currentTimeMillis();
        assertThat("Timestamp should be non‑negative", timestamp, greaterThanOrEqualTo(0L));
        assertThat("Timestamp should not be in the future", timestamp, lessThanOrEqualTo(now));

        // ----- test with a null payload -----
        ConfigurationEvent nullEvent = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(null);
        assertNotNull("Even with null data the event must be created", nullEvent);
        assertNull("Data should be null when null is supplied", nullEvent.getData());
        assertThat(nullEvent.getType(), is(ConfigurationEvent.Type.END_SUCCESS));
    }
}
