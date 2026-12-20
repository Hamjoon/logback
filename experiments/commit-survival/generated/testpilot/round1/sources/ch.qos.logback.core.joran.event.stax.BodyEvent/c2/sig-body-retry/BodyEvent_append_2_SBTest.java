package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.joran.spi.Location;

/**
 * Tests for {@link BodyEvent#append(String)}.
 */
public class BodyEvent_append_2_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a fresh BodyEvent instance with dummy name and location.
        BodyEvent event = new BodyEvent("dummyElement", new Location("dummyFile.xml", 0, 0));

        // Act: append two strings sequentially.
        event.append("Hello");
        event.append("World");

        // Use reflection to read the private 'text' field (the implementation detail
        // that stores the accumulated characters).
        Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);
        Object textObj = textField.get(event);

        // The field may be a StringBuilder (as in current Logback implementation) or a String.
        String actual;
        if (textObj instanceof StringBuilder) {
            actual = ((StringBuilder) textObj).toString();
        } else {
            actual = (String) textObj;
        }

        // Assert: the internal text should be the concatenation of the two inputs.
        assertEquals("HelloWorld", actual);
    }
}
