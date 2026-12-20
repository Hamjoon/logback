package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.xml.stream.Location;

/**
 * Tests for {@link StaxEvent#getLocation()}.
 */
public class StaxEvent_getLocation_2_STest {

    @Test
    public void testGetLocation() {
        // Arrange: create a mock Location
        Location mockLocation = Mockito.mock(Location.class);

        // Act: create the StaxEvent with the mocked Location
        StaxEvent staxEvent = new StaxEvent("test-event", mockLocation);

        // Assert: getLocation() should return the same Location instance supplied to the constructor
        assertSame(
                "The location returned by StaxEvent should be the one provided by the constructor",
                mockLocation,
                staxEvent.getLocation()
        );
    }
}
