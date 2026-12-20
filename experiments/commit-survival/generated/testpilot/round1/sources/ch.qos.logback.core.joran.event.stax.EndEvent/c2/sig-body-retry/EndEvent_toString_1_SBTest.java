package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link EndEvent#toString()}.
 */
public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a location string with known line/column numbers
        String location = "10,20";

        // The element name used in the EndEvent
        String elementName = "myElement";

        // Act: create the EndEvent and invoke toString()
        EndEvent endEvent = new EndEvent(location, elementName);
        String result = endEvent.toString();

        // Assert: verify the string format contains the name and location
        String expectedPrefix = "EndEvent(" + elementName + ")";
        assertTrue("Result should start with " + expectedPrefix, result.startsWith(expectedPrefix));
        assertTrue("Result should contain line number", result.contains("10"));
        assertTrue("Result should contain column number", result.contains("20"));
    }
}
