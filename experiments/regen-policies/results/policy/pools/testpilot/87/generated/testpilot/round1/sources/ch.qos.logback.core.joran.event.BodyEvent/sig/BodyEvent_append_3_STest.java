package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_append_3_STest {

    @Test
    public void testAppend() {
        // Arrange: create a fresh BodyEvent instance
        BodyEvent event = new BodyEvent();

        // Act: append several strings, including an empty string
        event.append("Hello");
        event.append("");
        event.append("World");

        // Assert: the internal body should be the concatenation of the inputs
        assertEquals("HelloWorld", event.getBody());

        // Additional sanity check: appending null should not throw and should be ignored
        // (BodyEvent's implementation treats null as a no‑op)
        try {
            event.append(null);
        } catch (Exception e) {
            fail("append(null) should not throw an exception");
        }
        // The body should remain unchanged
        assertEquals("HelloWorld", event.getBody());
    }
}
