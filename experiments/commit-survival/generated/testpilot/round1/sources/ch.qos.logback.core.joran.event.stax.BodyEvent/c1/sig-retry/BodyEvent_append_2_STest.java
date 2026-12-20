package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_append_2_STest {

    @Test
    public void testAppend() {
        // Create a fresh BodyEvent instance with an empty body and a null location
        BodyEvent event = new BodyEvent("", null);

        // Initially the body should be empty
        assertEquals("Initial body should be empty", "", event.getBody());

        // Append a non‑null string and verify the content
        event.append("hello");
        assertEquals("After first append", "hello", event.getBody());

        // Append a null value – the body must remain unchanged
        event.append(null);
        assertEquals("Appending null must not change body", "hello", event.getBody());

        // Append another string and verify concatenation
        event.append(" world");
        assertEquals("After second append", "hello world", event.getBody());

        // Append an empty string – body should stay the same
        event.append("");
        assertEquals("Appending empty string must not change body", "hello world", event.getBody());
    }
}
