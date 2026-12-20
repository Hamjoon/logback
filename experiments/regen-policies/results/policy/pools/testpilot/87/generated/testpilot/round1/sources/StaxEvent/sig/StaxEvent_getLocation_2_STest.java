package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.xml.stream.Location;
import javax.xml.stream.events.XMLEvent;

/**
 * Tests for {@link StaxEvent#getLocation()}.
 */
public class StaxEvent_getLocation_2_STest {

    @Test
    public void testGetLocation() {
        // Arrange: create a mock Location and a mock XMLEvent that returns it
        Location mockLocation = Mockito.mock(Location.class);
        XMLEvent mockEvent = Mockito.mock(XMLEvent.class);
        Mockito.when(mockEvent.getLocation()).thenReturn(mockLocation);

        // Act: create the StaxEvent with the mocked XMLEvent
        StaxEvent staxEvent = new StaxEvent(mockEvent);

        // Assert: getLocation() should return the same Location instance supplied by the XMLEvent
        assertSame("The location returned by StaxEvent should be the one provided by the underlying XMLEvent",
                mockLocation, staxEvent.getLocation());
    }
}
