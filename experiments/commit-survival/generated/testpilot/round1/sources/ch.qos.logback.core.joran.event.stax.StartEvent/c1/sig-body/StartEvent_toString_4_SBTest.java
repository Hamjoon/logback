package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Tests for {@link StartEvent#toString()}.
 */
public class StartEvent_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Locator that returns known line/column numbers
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(20);

        // The element name we will use for the StartEvent
        String elementName = "myElement";

        // Act: create the StartEvent and invoke toString()
        StartEvent startEvent = new StartEvent(elementName, mockLocator);
        String result = startEvent.toString();

        // Assert: the string must match the expected format
        String expected = "StartEvent(" + elementName + ")  [10,20]";
        assertEquals("StartEvent#toString() did not produce the expected output", expected, result);
    }
}
