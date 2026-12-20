package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link ConfigurationEvent#newPartialConfigurationEndedSuccessfullyEvent(Object)}.
 */
public class ConfigurationEvent_newPartialConfigurationEndedSuccessfullyEvent_5_STest {

    @Test
    public void testNewPartialConfigurationEndedSuccessfullyEvent() {
        // Arrange: a simple data object to be attached to the event
        String data = "sample-data";

        // Act: create the event using the factory method under test
        ConfigurationEvent event = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(data);

        // Assert: the event type must be the expected enum constant
        assertEquals(ConfigurationEvent.EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY,
                     event.getEventType());

        // Assert: the data payload must be the same instance we supplied
        assertSame(data, event.getData());

        // Assert: no throwable should be associated with a successful end event
        // (the method is named getException() in the current Logback API)
        assertNull(event.getException());

        // Assert: the timestamp should be set and be reasonably close to the current time
        long now = System.currentTimeMillis();
        assertThat(event.getTimeStamp(),
                   Matchers.allOf(
                       Matchers.greaterThanOrEqualTo(now - 1000L), // allow 1 s drift backwards
                       Matchers.lessThanOrEqualTo(now + 1000L)    // allow 1 s drift forwards
                   ));
    }
}
