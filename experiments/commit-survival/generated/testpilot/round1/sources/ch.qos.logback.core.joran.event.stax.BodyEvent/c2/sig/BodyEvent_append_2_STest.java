package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_append_2_STest {

    @Test
    public void testAppend() {
        // Create a fresh BodyEvent instance
        BodyEvent bodyEvent = new BodyEvent();

        // Append a normal string
        bodyEvent.append("Hello");
        // Append a null value – should be ignored and not throw an exception
        bodyEvent.append(null);
        // Append an empty string – should have no effect
        bodyEvent.append("");
        // Append another normal string
        bodyEvent.append("World");

        // Verify that the internal body contains the concatenated result of the non‑null, non‑empty inputs
        assertEquals("HelloWorld", bodyEvent.getBody());

        // Additional sanity check: the length of the stored body should match the expected length
        assertEquals(10, bodyEvent.getBody().length());
    }
}
