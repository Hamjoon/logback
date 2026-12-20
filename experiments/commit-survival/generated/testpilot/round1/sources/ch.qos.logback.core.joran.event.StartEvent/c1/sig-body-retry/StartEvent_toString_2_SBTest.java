package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

public class StartEvent_toString_2_SBTest {

    @Test
    public void testToString() {
        // Mock Attributes with two entries
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getLength()).thenReturn(2);
        Mockito.when(attributes.getLocalName(0)).thenReturn("attr1");
        Mockito.when(attributes.getValue(0)).thenReturn("val1");
        Mockito.when(attributes.getLocalName(1)).thenReturn("attr2");
        Mockito.when(attributes.getValue(1)).thenReturn("val2");

        // Mock Locator
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(10);
        Mockito.when(locator.getColumnNumber()).thenReturn(20);

        // Create the StartEvent instance.
        // The constructor now expects two additional String arguments
        // (namespaceURI and localName). Empty strings are sufficient for this test.
        StartEvent event = new StartEvent(
                new ElementPath(),
                "myTag",
                "",          // namespaceURI
                "",          // localName
                attributes,
                locator
        );

        // Expected string according to the implementation
        String expected = "StartEvent(myTag attr1=\"val1\" attr2=\"val2\")  [10,20]";

        // Verify
        assertEquals(expected, event.toString());
    }
}
