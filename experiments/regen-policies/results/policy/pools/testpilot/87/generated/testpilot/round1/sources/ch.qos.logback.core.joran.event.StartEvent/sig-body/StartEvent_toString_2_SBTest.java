package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

public class StartEvent_toString_2_SBTest {

    @Test
    public void testToString() {
        // Prepare element path with a single element name "test"
        ElementPath elementPath = new ElementPath("test");

        // Prepare a mock Locator that returns line 10 and column 20
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(10);
        Mockito.when(locator.getColumnNumber()).thenReturn(20);

        // Prepare attributes: one attribute name="value"
        AttributesImpl attributes = new AttributesImpl();
        attributes.addAttribute("", "name", "name", "CDATA", "value");

        // Create the StartEvent instance
        StartEvent event = new StartEvent(elementPath, locator, attributes);

        // Expected string according to StartEvent.toString() implementation
        String expected = "StartEvent(test name=\"value\")  [10,20]";

        // Verify the actual string matches the expected format
        assertEquals(expected, event.toString());
    }
}
