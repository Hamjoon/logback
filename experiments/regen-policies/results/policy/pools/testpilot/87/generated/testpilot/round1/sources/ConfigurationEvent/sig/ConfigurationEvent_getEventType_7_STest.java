package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ConfigurationEvent#getEventType()}.
 */
public class ConfigurationEvent_getEventType_7_STest {

    @Test
    public void testGetEventType() {
        // Arrange: create a ConfigurationEvent with a known EventType
        ConfigurationEvent.EventType expected = ConfigurationEvent.EventType.START;
        ConfigurationEvent event = new ConfigurationEvent(
                expected,          // event type
                "testOrigin",      // origin (arbitrary non‑null string)
                null,              // property name (not needed for this test)
                null               // property value (not needed for this test)
        );

        // Act & Assert: the getter must return the same enum instance that was supplied
        assertThat(event.getEventType(), Matchers.is(expected));
    }
}
