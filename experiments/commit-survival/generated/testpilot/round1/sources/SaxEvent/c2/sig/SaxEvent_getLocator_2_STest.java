package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Tests for {@link SaxEvent#getLocator()}.
 */
public class SaxEvent_getLocator_2_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator and a fresh SaxEvent instance.
        Locator mockLocator = Mockito.mock(Locator.class);
        SaxEvent event = new SaxEvent();

        // Verify the initial state (no locator set yet).
        assertNull("Locator should be null before being set", event.getLocator());

        // Act: set the mock locator.
        event.setLocator(mockLocator);

        // Assert: the getter returns exactly the same instance that was set.
        assertSame("Getter should return the locator that was set", mockLocator, event.getLocator());
    }
}
