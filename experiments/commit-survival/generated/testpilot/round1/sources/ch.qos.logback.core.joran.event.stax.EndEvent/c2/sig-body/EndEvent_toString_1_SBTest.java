package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Tests for {@link EndEvent#toString()}.
 */
public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Locator (Location) with known line/column numbers
        Locator mockLocation = Mockito.mock(Locator.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(20);

        // The element name used in the EndEvent
        String elementName = "myElement";

        // Act: create the EndEvent and invoke toString()
        EndEvent endEvent = new EndEvent(mockLocation, elementName);
        String result = endEvent.toString();

        // Assert: verify the string format matches the implementation contract
        String expected = "EndEvent(" + elementName + ")  [10,20]";
        assertEquals("EndEvent#toString() should format name and location correctly", expected, result);
    }
}
