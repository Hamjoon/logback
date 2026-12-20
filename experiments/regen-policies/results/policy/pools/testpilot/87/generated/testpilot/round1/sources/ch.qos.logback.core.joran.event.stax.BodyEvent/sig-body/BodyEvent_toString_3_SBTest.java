package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.Location;

public class BodyEvent_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock a Location with known line/column numbers
        Location mockLocation = Mockito.mock(Location.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(7);

        String text = "sample body text";

        // BodyEvent constructor expects a Location and the text content
        BodyEvent event = new BodyEvent(mockLocation, text);

        // Act
        String actual = event.toString();

        // Assert: the format must be exactly as defined in BodyEvent#toString()
        String expected = "BodyEvent(" + text + ")" + 42 + "," + 7;
        assertEquals(expected, actual);
    }
}
