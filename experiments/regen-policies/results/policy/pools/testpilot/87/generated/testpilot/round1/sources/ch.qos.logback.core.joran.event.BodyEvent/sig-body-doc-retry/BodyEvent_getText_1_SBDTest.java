package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBDTest {

    @Test
    public void testGetText() {
        // Case 1: non‑null text should be trimmed (both leading and trailing spaces)
        BodyEvent eventWithSpaces = new BodyEvent("   some text with spaces   ", (Locator) null);
        assertEquals("some text with spaces", eventWithSpaces.getText());

        // Case 2: null text should be returned as null (no trimming attempted)
        BodyEvent eventWithNull = new BodyEvent(null, (Locator) null);
        assertNull(eventWithNull.getText());
    }
}
