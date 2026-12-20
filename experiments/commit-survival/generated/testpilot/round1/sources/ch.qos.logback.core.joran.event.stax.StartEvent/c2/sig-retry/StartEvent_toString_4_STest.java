package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Test for {@link StartEvent#toString()}.
 */
public class StartEvent_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange: create a simple element path and a single attribute
        ElementPath elementPath = new ElementPath();

        // Build an iterator of logback's Attribute objects (the constructor of StartEvent expects this)
        List<Attribute> attributeList = new ArrayList<>();
        attributeList.add(new Attribute("attr", "value"));
        Iterator<Attribute> attrs = attributeList.iterator();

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
