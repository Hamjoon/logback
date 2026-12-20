package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Location;
import javax.xml.stream.events.XMLEvent;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Test class for {@link StaxEvent#getLocation()}.
 */
public class StaxEvent_getLocation_2_SBTest {

    @Test
    public void testGetLocation() {
        // Arrange: create mocks for the constructor arguments
        Location mockLocation = Mockito.mock(Location.class);
        XMLEvent mockEvent = Mockito.mock(XMLEvent.class);

        // Act: instantiate StaxEvent with the mocked location and event
        StaxEvent staxEvent = new StaxEvent(mockLocation, mockEvent);

        // Assert: getLocation should return the same instance that was supplied to the constructor
        assertSame("The returned Location should be the same instance passed to the constructor",
                mockLocation, staxEvent.getLocation());
    }
}
