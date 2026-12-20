package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBDTest {

    @Test
    public void testGetText() {
        // Text with leading and trailing spaces should be trimmed
        BodyEvent eventWithSpaces = new BodyEvent("  hello world  ", (Locator) null);
        assertEquals("hello world", eventWithSpaces.getText());

        // Null text should be returned as null (no trimming)
        BodyEvent eventWithNull = new BodyEvent(null, (Locator) null);
        assertNull(eventWithNull.getText());
    }
}
