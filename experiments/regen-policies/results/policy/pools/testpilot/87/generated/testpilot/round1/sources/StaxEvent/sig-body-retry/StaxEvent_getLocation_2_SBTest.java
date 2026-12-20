package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.LocationInfo;
import javax.xml.stream.events.XMLEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StaxEvent#getLocation()}.
 *
 * The original test used the non‑existent {@code ch.qos.logback.core.joran.spi.Location}
 * class. In Logback the concrete implementation is {@code LocationInfo}, which
 * implements the {@code Location} interface. This test now creates a
 * {@code LocationInfo} instance, passes it to the {@code StaxEvent} constructor,
 * and verifies that {@code getLocation()} returns the same instance.
 */
public class StaxEvent_getLocation_2_SBTest {

    @Test
    public void testGetLocation() {
        // Arrange: create a concrete LocationInfo instance and a mock XMLEvent
        LocationInfo expectedLocation = new LocationInfo();
        expectedLocation.setLineNumber(42);
        expectedLocation.setColumnNumber(7);
        expectedLocation.setFileName("test.xml");

        XMLEvent mockXmlEvent = Mockito.mock(XMLEvent.class);

        // StaxEvent has a constructor that accepts a LocationInfo and an XMLEvent
        StaxEvent staxEvent = new StaxEvent(expectedLocation, mockXmlEvent);

        // Act: retrieve the location from the event
        // getLocation() returns the Location interface; we cast back to LocationInfo
        LocationInfo actualLocation = (LocationInfo) staxEvent.getLocation();

        // Assert: the returned location should be the same instance we supplied
        assertSame(
                "The location returned by getLocation() should be the same instance passed to the constructor",
                expectedLocation,
                actualLocation
        );

        // Additional sanity checks on the location's content
        assertEquals(42, actualLocation.getLineNumber());
        assertEquals(7, actualLocation.getColumnNumber());
        assertEquals("test.xml", actualLocation.getFileName());
    }
}
