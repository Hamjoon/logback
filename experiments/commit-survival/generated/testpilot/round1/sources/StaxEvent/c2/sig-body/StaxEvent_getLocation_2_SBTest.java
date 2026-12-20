package ch.qos.logback.core.joran.event.stax;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.Location;
import javax.xml.stream.events.XMLEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.joran.event.stax.StaxEvent
// public Location getLocation()
// public Location getLocation() {
//         return location;
//     }
public class StaxEvent_getLocation_2_SBTest {

    @Test
    public void testGetLocation() {
        // Arrange: create a Location instance and a mock XMLEvent
        Location expectedLocation = new Location("test.xml", 10, 20);
        XMLEvent mockEvent = Mockito.mock(XMLEvent.class);

        // Create the StaxEvent with the above objects
        StaxEvent staxEvent = new StaxEvent(expectedLocation, mockEvent);

        // Act: retrieve the location from the StaxEvent
        Location actualLocation = staxEvent.getLocation();

        // Assert: the returned location should be the same instance we supplied
        assertNotNull(actualLocation);
        assertThat(actualLocation, Matchers.sameInstance(expectedLocation));
    }
}
