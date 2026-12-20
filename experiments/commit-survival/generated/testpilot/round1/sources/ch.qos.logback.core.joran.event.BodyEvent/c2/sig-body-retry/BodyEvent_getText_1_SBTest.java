package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() {
        // Case 1: non‑null text should be trimmed
        BodyEvent eventWithSpaces = new BodyEvent("  hello world  ", null);
        String trimmed = eventWithSpaces.getText();
        assertEquals("hello world", trimmed);

        // Case 2: null text should be returned as null (no NPE)
        BodyEvent eventWithNull = new BodyEvent(null, null);
        assertNull(eventWithNull.getText());
    }
}
