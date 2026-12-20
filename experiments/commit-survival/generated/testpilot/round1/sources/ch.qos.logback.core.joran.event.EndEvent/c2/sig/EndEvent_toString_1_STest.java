package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link EndEvent#toString()}.
 */
public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create an EndEvent with a known element name and line number.
        EndEvent event = new EndEvent("myElement", 123);

        // Act: obtain the string representation.
        String result = event.toString();

        // Assert: the result should not be null and must contain both the class name
        // and the element name that we supplied.
        assertNotNull("toString() returned null", result);
        assertThat("toString() does not contain expected information",
                result,
                Matchers.allOf(
                        Matchers.containsString("EndEvent"),
                        Matchers.containsString("myElement")
                ));
    }
}
