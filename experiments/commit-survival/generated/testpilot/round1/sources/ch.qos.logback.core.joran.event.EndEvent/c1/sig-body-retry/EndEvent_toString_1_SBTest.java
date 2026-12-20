package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;
import static org.mockito.Mockito.*;

public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Locator with known line/column numbers
        Locator locator = mock(Locator.class);
        when(locator.getLineNumber()).thenReturn(10);
        when(locator.getColumnNumber()).thenReturn(20);

        // The qualified name to be used in the event
        String qName = "myElement";

        // Act: create the EndEvent (using empty strings for namespaceURI and localName) and invoke toString()
        EndEvent event = new EndEvent("", "", qName, locator);
        String actual = event.toString();

        // Assert: verify the string matches the expected format
        String expected = "  EndEvent(" + qName + ")  [" + 10 + "," + 20 + "]";
        assertEquals(expected, actual);
    }
}
