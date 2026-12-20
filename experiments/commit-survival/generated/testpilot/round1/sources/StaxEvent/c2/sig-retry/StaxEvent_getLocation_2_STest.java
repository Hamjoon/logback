package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.xml.stream.Location;
import javax.xml.stream.events.XMLEvent;
import org.mockito.Mockito;

/**
 * Tests for {@link StaxEvent#getLocation()}.
 */
public class StaxEvent_getLocation_2_STest {

    @Test
    public void testGetLocation() {
        // Arrange: create a mock XMLEvent that returns a mock Location
        XMLEvent mockEvent = Mockito.mock(XMLEvent.class);
        Location mockLocation = Mockito.mock(Location.class);
        Mockito.when(mockEvent.getLocation()).thenReturn(mockLocation);

        // Act: construct the StaxEvent with the mocked XMLEvent
        StaxEvent staxEvent = new StaxEvent(mockEvent);

        // Assert: getLocation() should return the same Location instance supplied by the XMLEvent
        assertSame(
                "StaxEvent should delegate getLocation() to the underlying XMLEvent",
                mockLocation,
                staxEvent.getLocation()
        );
    }
}
