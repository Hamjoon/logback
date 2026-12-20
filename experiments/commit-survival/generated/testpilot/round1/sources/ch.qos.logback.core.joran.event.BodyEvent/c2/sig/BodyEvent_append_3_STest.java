package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_append_3_STest {

    @Test
    public void testAppend() {
        // Create a fresh BodyEvent instance
        BodyEvent event = new BodyEvent();

        // Initially the body should be empty
        assertEquals("", event.getBody());

        // Append a normal string
        event.append("Hello");
        assertEquals("Hello", event.getBody());

        // Append a null reference – StringBuilder appends the literal "null"
        event.append(null);
        assertEquals("Hellonull", event.getBody());

        // Append another string to ensure concatenation works correctly
        event.append("World");
        assertEquals("HellonullWorld", event.getBody());

        // Append an empty string – body should remain unchanged
        event.append("");
        assertEquals("HellonullWorld", event.getBody());
    }
}
