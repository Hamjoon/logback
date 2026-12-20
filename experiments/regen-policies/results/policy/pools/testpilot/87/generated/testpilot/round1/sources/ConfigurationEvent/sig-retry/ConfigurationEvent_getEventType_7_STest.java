package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ConfigurationEvent#getEventType()}.
 *
 * The test does not rely on a specific enum constant name (e.g. {@code START})
 * because the actual {@code EventType} constants may differ between Logback
 * versions. Instead it picks the first constant returned by {@code values()}
 * and verifies that the getter returns exactly the same instance that was
 * supplied to the constructor.
 */
public class ConfigurationEvent_getEventType_7_STest {

    @Test
    public void testGetEventType() {
        // Arrange: obtain any available EventType constant
        ConfigurationEvent.EventType[] allTypes = ConfigurationEvent.EventType.values();
        assertTrue("EventType enum should contain at least one constant", allTypes.length > 0);
        ConfigurationEvent.EventType expected = allTypes[0];

        // The constructor of ConfigurationEvent (in the current Logback API) expects
        // only the event type and the origin object.
        ConfigurationEvent event = new ConfigurationEvent(
                expected,          // event type
                "testOrigin"       // origin (arbitrary non‑null object)
        );

        // Act & Assert: the getter must return the same enum instance that was supplied
        assertThat(event.getEventType(), Matchers.is(expected));
    }
}
