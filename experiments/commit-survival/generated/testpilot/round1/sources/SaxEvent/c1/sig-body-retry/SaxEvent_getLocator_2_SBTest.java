package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.assertSame;

public class SaxEvent_getLocator_2_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator and a SaxEvent instance with it
        Locator mockLocator = Mockito.mock(Locator.class);
        SaxEvent event = new SaxEvent("elem", "http://example.com/ns", "elem", mockLocator);

        // Act: retrieve the locator via the getter
        Locator returnedLocator = event.getLocator();

        // Assert: the returned locator should be the same instance that was passed to the constructor
        assertSame("SaxEvent#getLocator() should return the locator that was set", mockLocator, returnedLocator);
    }
}
