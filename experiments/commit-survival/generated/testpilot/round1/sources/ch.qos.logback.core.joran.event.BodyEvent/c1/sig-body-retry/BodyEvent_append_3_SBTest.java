package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.xml.sax.Locator;

/**
 * Tests for {@link BodyEvent#append(String)}.
 */
public class BodyEvent_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a fresh BodyEvent instance with an empty name and a null locator.
        BodyEvent event = new BodyEvent("", (Locator) null);

        // Use reflection to obtain the private 'text' field.
        Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);

        // Act & Assert: initial text should be empty (or null, depending on implementation).
        Object initial = textField.get(event);
        // Accept both null and empty string as a valid initial state.
        assertTrue("Initial text should be null or empty", initial == null || "".equals(initial));

        // Append first fragment.
        event.append("hello");
        assertEquals("hello", textField.get(event));

        // Append second fragment.
        event.append(" world");
        assertEquals("hello world", textField.get(event));

        // Append an empty string – should leave the text unchanged.
        event.append("");
        assertEquals("hello world", textField.get(event));

        // Append a null string – the implementation concatenates, resulting in the literal "null".
        // This behaviour is verified to ensure no NullPointerException is thrown.
        event.append(null);
        assertEquals("hello worldnull", textField.get(event));
    }
}
