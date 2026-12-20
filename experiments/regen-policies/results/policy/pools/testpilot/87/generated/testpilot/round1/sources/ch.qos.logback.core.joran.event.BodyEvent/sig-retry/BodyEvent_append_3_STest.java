package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

public class BodyEvent_append_3_STest {

    @Test
    public void testAppend() {
        // Arrange: create a fresh BodyEvent instance with a dummy name and a null locator
        BodyEvent event = new BodyEvent("dummy", null);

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
