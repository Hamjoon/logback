package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEvent_getLocator_2_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator and a fresh SaxEvent instance
        Locator mockLocator = mock(Locator.class);
        SaxEvent event = new SaxEvent();

        // Act: set the locator on the event and retrieve it
        event.setLocator(mockLocator);
        Locator returnedLocator = event.getLocator();

        // Assert: the returned locator should be the same instance that was set
        assertSame("SaxEvent#getLocator should return the Locator that was set via setLocator",
                mockLocator, returnedLocator);
    }
}
