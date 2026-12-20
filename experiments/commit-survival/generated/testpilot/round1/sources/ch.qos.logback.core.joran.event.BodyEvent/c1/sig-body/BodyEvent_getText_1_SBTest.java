package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() {
        // When text is non‑null it should be trimmed.
        BodyEvent eventWithSpaces = new BodyEvent("  hello world  ");
        assertEquals("hello world", eventWithSpaces.getText());

        // When text is null the method should return null.
        BodyEvent eventWithNull = new BodyEvent(null);
        assertNull(eventWithNull.getText());
    }
}
