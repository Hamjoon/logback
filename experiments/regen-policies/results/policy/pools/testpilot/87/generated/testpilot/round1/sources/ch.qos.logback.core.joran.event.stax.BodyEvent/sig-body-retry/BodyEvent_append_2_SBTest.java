package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;

import static org.junit.Assert.*;

public class BodyEvent_append_2_SBTest {

    @Test
    public void testAppend() {
        // Arrange: create a fresh BodyEvent instance with an empty initial text
        // and a dummy Location (the actual values are irrelevant for this test)
        BodyEvent event = new BodyEvent("", new Location());

        // Act & Assert: first append
        event.append("hello");
        assertEquals("hello", event.getText());

        // Act & Assert: second append should concatenate
        event.append(" world");
        assertEquals("hello world", event.getText());

        // Act & Assert: appending an empty string leaves the text unchanged
        event.append("");
        assertEquals("hello world", event.getText());

        // Act & Assert: appending null should be ignored (no NPE, text unchanged)
        // The contract in Logback treats null as an empty string.
        // We verify that the method does not throw and the text stays the same.
        try {
            event.append(null);
        } catch (Exception e) {
            fail("append(null) should not throw an exception, but threw: " + e);
        }
        assertEquals("hello world", event.getText());
    }
}
