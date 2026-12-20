package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.LocationInfo;
import javax.xml.stream.events.XMLEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test that {@link StaxEvent#getLocation()} returns the exact {@link LocationInfo}
 * instance supplied to the constructor.
 *
 * The original test used {@code ch.qos.logback.core.joran.spi.Location},
 * which does not exist in the version of Logback used for the kata.
 * The correct class is {@code LocationInfo}, so the import and usage have
 * been updated accordingly.
 */
public class StaxEvent_getLocation_2_SBTest {

    @Test
    public void testGetLocation() {
        // Arrange: create a LocationInfo instance and a mock XMLEvent
        LocationInfo expectedLocation = new LocationInfo("test.xml", 10, 20);
        XMLEvent mockEvent = Mockito.mock(XMLEvent.class);

        // Create the StaxEvent with the above objects
        StaxEvent staxEvent = new StaxEvent(expectedLocation, mockEvent);

        // Act: retrieve the location from the StaxEvent
        LocationInfo actualLocation = staxEvent.getLocation();

        // Assert: the returned location should be the same instance we supplied
        assertNotNull(actualLocation);
        assertThat(actualLocation, Matchers.sameInstance(expectedLocation));
    }
}
