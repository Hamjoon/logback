package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Test for {@link StartEvent#toString()}.
 */
public class StartEvent_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange: create a simple element path and a single attribute
        ElementPath elementPath = new ElementPath();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");

        // Act: instantiate the StartEvent and obtain its string representation
        StartEvent event = new StartEvent(elementPath, "myElement", attrs, false);
        String result = event.toString();

        // Assert: the result should not be null and must contain the key pieces of information
        assertNotNull("toString() should not return null", result);
        assertThat("toString() should contain element name, attribute name/value and empty‑element flag",
                result,
                Matchers.allOf(
                        Matchers.containsString("myElement"),
                        Matchers.containsString("attr"),
                        Matchers.containsString("value"),
                        Matchers.containsString("false")
                ));
    }
}
