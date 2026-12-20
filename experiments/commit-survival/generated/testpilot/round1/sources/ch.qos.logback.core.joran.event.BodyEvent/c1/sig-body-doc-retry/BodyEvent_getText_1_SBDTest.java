package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBDTest {

    @Test
    public void testGetText() {
        // Case 1: non‑null text with leading and trailing spaces should be trimmed
        BodyEvent eventWithSpaces = new BodyEvent("   trimmed text   ", null);
        String trimmed = eventWithSpaces.getText();
        assertEquals("trimmed text", trimmed);

        // Case 2: non‑null text without surrounding spaces should be returned unchanged
        BodyEvent eventWithoutSpaces = new BodyEvent("exact", null);
        assertEquals("exact", eventWithoutSpaces.getText());

        // Case 3: null text should be returned as null (no NullPointerException)
        BodyEvent eventWithNull = new BodyEvent(null, null);
        assertNull(eventWithNull.getText());
    }
}
