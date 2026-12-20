package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class BodyEvent_toString_2_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Locator with known line/column numbers
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(20);

        // BodyEvent text to be used in the test
        String bodyText = "sample";

        // Act: create the BodyEvent (constructor expects body first, then locator) and invoke toString()
        BodyEvent event = new BodyEvent(bodyText, mockLocator);
        String result = event.toString();

        // Assert: verify the format matches the implementation contract
        // BodyEvent.toString() is defined as "BodyEvent(" + body + ")" + "@" + line + ":" + column
        String expected = "BodyEvent(" + bodyText + ")" + "@" + 10 + ":" + 20;
        assertEquals("BodyEvent.toString() should format text and locator correctly", expected, result);
    }
}
