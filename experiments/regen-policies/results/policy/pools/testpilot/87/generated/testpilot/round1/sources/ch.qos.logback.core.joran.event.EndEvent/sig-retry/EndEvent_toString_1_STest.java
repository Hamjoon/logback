package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link EndEvent#toString()}.
 */
public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create an EndEvent with a known element name.
        // The EndEvent constructor requires element name, namespace URI, prefix and a Locator.
        // For this test we only care about the element name, so the other arguments are set to null.
        String elementName = "myTestElement";
        Locator locator = null; // no location information needed for this test
        EndEvent endEvent = new EndEvent(elementName, null, null, locator);

        // Act: obtain the string representation.
        String result = endEvent.toString();

        // Assert: the result is not null and contains both the class name and the element name.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the class identifier and the element name",
                result,
                Matchers.allOf(
                        Matchers.containsString("EndEvent"),
                        Matchers.containsString(elementName)
                ));
    }
}
