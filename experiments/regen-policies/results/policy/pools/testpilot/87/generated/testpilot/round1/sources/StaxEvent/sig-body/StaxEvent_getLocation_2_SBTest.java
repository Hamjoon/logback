package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import ch.qos.logback.core.joran.spi.Location;
import javax.xml.stream.events.XMLEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StaxEvent_getLocation_2_SBTest {

    @Test
    public void testGetLocation() {
        // Arrange: create a concrete Location instance and a mock XMLEvent
        Location expectedLocation = new Location();
        expectedLocation.setLineNumber(42);
        expectedLocation.setColumnNumber(7);
        expectedLocation.setFileName("test.xml");

        XMLEvent mockXmlEvent = Mockito.mock(XMLEvent.class);

        // StaxEvent has a constructor that accepts a Location and an XMLEvent
        StaxEvent staxEvent = new StaxEvent(expectedLocation, mockXmlEvent);

        // Act: retrieve the location from the event
        Location actualLocation = staxEvent.getLocation();

        // Assert: the returned location should be the same instance we supplied
        assertSame("The location returned by getLocation() should be the same instance passed to the constructor",
                expectedLocation, actualLocation);

        // Additional sanity checks on the location's content
        assertEquals(42, actualLocation.getLineNumber());
        assertEquals(7, actualLocation.getColumnNumber());
        assertEquals("test.xml", actualLocation.getFileName());
    }
}
