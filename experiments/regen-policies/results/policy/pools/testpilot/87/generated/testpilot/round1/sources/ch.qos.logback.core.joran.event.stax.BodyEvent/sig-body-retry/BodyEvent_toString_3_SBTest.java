package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.Location;
import java.lang.reflect.Field;

public class BodyEvent_toString_3_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: mock a Location with known line/column numbers
        Location mockLocation = Mockito.mock(Location.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(7);

        String text = "sample body text";

        // BodyEvent constructor in the version under test accepts only the text.
        BodyEvent event = new BodyEvent(text);

        // Inject the mocked Location via reflection (the field is named "location").
        Field locationField = BodyEvent.class.getDeclaredField("location");
        locationField.setAccessible(true);
        locationField.set(event, mockLocation);

        // Act
        String actual = event.toString();

        // Assert: the format must be exactly as defined in BodyEvent#toString()
        String expected = "BodyEvent(" + text + ")" + 42 + "," + 7;
        assertEquals(expected, actual);
    }
}
