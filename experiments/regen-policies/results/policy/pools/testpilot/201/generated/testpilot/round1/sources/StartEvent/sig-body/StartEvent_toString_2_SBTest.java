package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class StartEvent_toString_2_SBTest {

    @Test
    public void testToString() {
        // Mock Attributes with two entries
        Attributes attributes = mock(Attributes.class);
        when(attributes.getLength()).thenReturn(2);
        when(attributes.getLocalName(0)).thenReturn("attr1");
        when(attributes.getValue(0)).thenReturn("value1");
        when(attributes.getLocalName(1)).thenReturn("attr2");
        when(attributes.getValue(1)).thenReturn("value2");

        // Mock Locator
        Locator locator = mock(Locator.class);
        when(locator.getLineNumber()).thenReturn(10);
        when(locator.getColumnNumber()).thenReturn(20);

        // Create the StartEvent instance
        StartEvent event = new StartEvent(new ElementPath(), "myElement", attributes, locator);

        // Expected string according to the implementation
        String expected = "StartEvent(myElement attr1=\"value1\" attr2=\"value2\")  [10,20]";

        // Verify the toString output
        assertEquals(expected, event.toString());
    }
}
