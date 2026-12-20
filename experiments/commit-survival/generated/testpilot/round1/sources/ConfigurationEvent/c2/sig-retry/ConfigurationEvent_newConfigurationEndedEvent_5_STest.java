package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationEndedEvent(Object)}.
 *
 * The original test tried to access {@code ConfigurationEvent.Type} and {@code getType()},
 * but those members are not present in the version of Logback used for the compilation.
 * This revised test focuses on the observable behaviour that is guaranteed by the API:
 * the returned event is non‑null, it stores the supplied data object, and its
 * {@code toString()} representation mentions the {@code END} event.
 */
public class ConfigurationEvent_newConfigurationEndedEvent_5_STest {

    @Test
    public void testNewConfigurationEndedEvent() {
        // Arrange: create a sample payload
        String payload = "sample-data";

        // Act: invoke the factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(payload);

        // Assert: the event must be non‑null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // Assert: the data stored in the event must be the same instance we passed
        assertSame("The event data should be the same object that was supplied",
                payload, event.getData());

        // Additional sanity check: the string representation should contain the type name END
        assertThat("toString() should contain the type name END",
                event.toString(), Matchers.containsString("END"));
    }
}
