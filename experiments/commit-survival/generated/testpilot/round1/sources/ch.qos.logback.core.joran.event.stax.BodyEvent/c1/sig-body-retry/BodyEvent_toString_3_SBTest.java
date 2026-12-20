package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BodyEvent_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock a Locator that returns known line/column numbers
        Locator mockLocation = mock(Locator.class);
        when(mockLocation.getLineNumber()).thenReturn(10);
        when(mockLocation.getColumnNumber()).thenReturn(20);

        // The text that the BodyEvent will hold
        String bodyText = "sample body";

        // Act: create the BodyEvent, attach the locator and invoke toString()
        BodyEvent event = new BodyEvent(bodyText);
        // BodyEvent inherits the setLocator method from StaxEvent
        event.setLocator(mockLocation);
        String result = event.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "BodyEvent(" + bodyText + ")@" + 10 + "," + 20;
        assertEquals("BodyEvent.toString() should format text and location correctly", expected, result);
    }
}
