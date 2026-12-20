package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EndEvent#toString()}.
 */
public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: use null for Location (its value is irrelevant for toString)
        String elementName = "myElement";

        // Act: instantiate the EndEvent and obtain its string representation
        EndEvent endEvent = new EndEvent(null, elementName);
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
