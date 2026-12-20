package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() {
        // When text is non‑null it should be trimmed.
        BodyEvent eventWithSpaces = new BodyEvent("  hello world  ", (Locator) null);
        assertEquals("hello world", eventWithSpaces.getText());

        // When text is null the method should return null.
        BodyEvent eventWithNull = new BodyEvent(null, (Locator) null);
        assertNull(eventWithNull.getText());
    }
}
