package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.EndEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EndEvent#toString()}.
 */
public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a mock Location (the actual value is irrelevant for the toString test)
        Location mockLocation = Mockito.mock(Location.class);
        // The element name we will use for the EndEvent
        String elementName = "myElement";

        // Act: instantiate the EndEvent and obtain its string representation
        EndEvent endEvent = new EndEvent(mockLocation, elementName);
        String result = endEvent.toString();

        // Assert: the result should not be null and must contain both the class name and the element name
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain class identifier and element name",
                result,
                Matchers.allOf(
                        Matchers.containsString("EndEvent"),
                        Matchers.containsString(elementName)
                ));
    }
}
