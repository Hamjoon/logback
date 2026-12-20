package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class BodyEvent_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock a Locator with known line/column numbers
        Locator mockLocation = Mockito.mock(Locator.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(20);

        // BodyEvent with sample text
        BodyEvent event = new BodyEvent(mockLocation, "sample");

        // Act: obtain the string representation
        String result = event.toString();

        // Assert: verify the format matches the implementation contract
        assertEquals("BodyEvent(sample)10,20", result);
    }
}
