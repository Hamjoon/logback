package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link BodyEvent#append(String)}.
 */
public class BodyEvent_append_2_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a fresh BodyEvent instance with an empty initial text and a null location.
        BodyEvent event = new BodyEvent("", null);

        // Act: append two strings sequentially.
        event.append("Hello");
        event.append("World");

        // Use reflection to read the private 'text' field that stores the accumulated value.
        Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);
        String accumulated = (String) textField.get(event);

        // Assert: the internal text should be the concatenation of the two inputs.
        assertEquals("HelloWorld", accumulated);
    }
}
