package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link BodyEvent#append(String)}.
 */
public class BodyEvent_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Create a fresh BodyEvent instance.
        BodyEvent event = new BodyEvent();

        // Access the private 'text' field via reflection.
        Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);

        // Initially the text should be the empty string (as per BodyEvent's contract).
        assertEquals("Initial text should be empty", "", textField.get(event));

        // Append a first fragment and verify.
        event.append("hello");
        assertEquals("After first append", "hello", textField.get(event));

        // Append a second fragment and verify concatenation.
        event.append(" world");
        assertEquals("After second append", "hello world", textField.get(event));

        // Append an empty string – the content must stay unchanged.
        event.append("");
        assertEquals("After appending empty string", "hello world", textField.get(event));
    }
}
