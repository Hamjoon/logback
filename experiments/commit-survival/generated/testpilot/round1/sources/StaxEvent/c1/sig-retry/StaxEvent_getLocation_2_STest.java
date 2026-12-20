package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.xml.stream.Location;

/**
 * Tests for {@link StaxEvent#getLocation()}.
 */
public class StaxEvent_getLocation_2_STest {

    @Test
    public void testGetLocation() {
        // Arrange: create a mock Location with known values
        Location mockLocation = Mockito.mock(Location.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(7);
        // getCharacterOffset returns an int, not a long
        Mockito.when(mockLocation.getCharacterOffset()).thenReturn(123);
        Mockito.when(mockLocation.getPublicId()).thenReturn("publicId");
        Mockito.when(mockLocation.getSystemId()).thenReturn("systemId");

        // Act: create a StaxEvent using the mock location
        // The StaxEvent constructor expects only a name and a Location
        StaxEvent event = new StaxEvent("testElement", mockLocation);

        // Assert: the location returned by getLocation() is the same instance
        assertSame(
                "The returned Location should be the same instance supplied to the constructor",
                mockLocation, event.getLocation());

        // Additionally verify that the location's properties are accessible through the event
        Location returned = event.getLocation();
        assertEquals(42, returned.getLineNumber());
        assertEquals(7, returned.getColumnNumber());
        assertEquals(123, returned.getCharacterOffset());
        assertEquals("publicId", returned.getPublicId());
        assertEquals("systemId", returned.getSystemId());

        // Use Hamcrest for a more expressive check (optional)
        assertThat("Location should not be null", returned, Matchers.notNullValue());
    }
}
