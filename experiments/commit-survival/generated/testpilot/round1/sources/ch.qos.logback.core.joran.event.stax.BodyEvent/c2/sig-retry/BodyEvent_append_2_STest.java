package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;

import static org.junit.Assert.*;

public class BodyEvent_append_2_STest {

    @Test
    public void testAppend() {
        // BodyEvent requires a name and a Location – we can safely pass null for the location in this test
        BodyEvent bodyEvent = new BodyEvent("body", (Location) null);

        // Append a normal string
        bodyEvent.append("Hello");
        // Append a null value – should be ignored and not throw an exception
        bodyEvent.append(null);
        // Append an empty string – should have no effect
        bodyEvent.append("");
        // Append another normal string
        bodyEvent.append("World");

        // The BodyEvent API exposes the accumulated text via getBodyString()
        String actualBody = bodyEvent.getBodyString();

        // Verify that the internal body contains the concatenated result of the non‑null, non‑empty inputs
        assertEquals("HelloWorld", actualBody);

        // Additional sanity check: the length of the stored body should match the expected length
        assertEquals(10, actualBody.length());
    }
}
