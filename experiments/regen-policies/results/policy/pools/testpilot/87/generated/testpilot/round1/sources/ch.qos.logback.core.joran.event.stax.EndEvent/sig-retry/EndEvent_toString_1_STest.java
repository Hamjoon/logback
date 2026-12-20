package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.EndEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a mock Location that will be used by EndEvent
        Location mockLocation = mock(Location.class);
        when(mockLocation.toString()).thenReturn("MockLocation");

        // The string argument that EndEvent expects (normally the name of the element)
        String elementName = "MockEndElement";

        // Act: instantiate EndEvent with the mock location and invoke toString()
        EndEvent endEvent = new EndEvent(elementName, mockLocation);
        String result = endEvent.toString();

        // Assert: the result should be non‑null and contain both the element name
        // and the mock location's string representation
        assertNotNull("EndEvent.toString() should not return null", result);
        assertThat("EndEvent.toString() should include the element name",
                result, Matchers.containsString(elementName));
        assertThat("EndEvent.toString() should include the underlying Location's string",
                result, Matchers.containsString("MockLocation"));
    }
}
