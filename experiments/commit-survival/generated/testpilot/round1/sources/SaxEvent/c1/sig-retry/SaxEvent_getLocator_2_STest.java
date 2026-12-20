package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEvent_getLocator_2_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator and a SaxEvent instance with dummy values
        Locator mockLocator = mock(Locator.class);
        String name = "testName";
        String namespaceURI = "http://example.com";
        String qName = "test:qName";

        // Act: construct the SaxEvent with the mock Locator and retrieve it
        SaxEvent event = new SaxEvent(name, namespaceURI, qName, mockLocator);
        Locator returnedLocator = event.getLocator();

        // Assert: the returned locator should be the same instance that was passed to the constructor
        assertSame(
                "SaxEvent#getLocator should return the Locator that was supplied via the constructor",
                mockLocator,
                returnedLocator
        );
    }
}
