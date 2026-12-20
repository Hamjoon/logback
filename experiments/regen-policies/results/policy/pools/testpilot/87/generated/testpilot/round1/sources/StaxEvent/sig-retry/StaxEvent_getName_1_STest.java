package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link StaxEvent#getName()}.
 */
public class StaxEvent_getName_1_STest {

    @Test
    public void testGetName() {
        // Mock a Location – the actual values are irrelevant for this test.
        Location mockLocation = Mockito.mock(Location.class);

        // Create the StaxEvent using the constructor that accepts a name and a location.
        StaxEvent staxEvent = new StaxEvent("testElement", mockLocation);

        // Verify that getName() returns the name we supplied.
        assertEquals("testElement", staxEvent.getName());
    }
}
