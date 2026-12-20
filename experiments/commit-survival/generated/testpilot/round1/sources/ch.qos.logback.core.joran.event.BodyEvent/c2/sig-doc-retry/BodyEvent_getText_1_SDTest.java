package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class BodyEvent_getText_1_SDTest {

    private static Locator locator(int line, int column) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        return loc;
    }

    @Test
    public void testGetText() {
        // Text with leading and trailing spaces – only trailing spaces should be removed
        BodyEvent eventWithSpaces = new BodyEvent("  hello world   ", locator(1, 2));
        String trimmed = eventWithSpaces.getText();
        assertEquals("  hello world", trimmed);

        // Text without trailing spaces should be returned unchanged
        BodyEvent eventNoTrailing = new BodyEvent("foo", locator(0, 0));
        assertEquals("foo", eventNoTrailing.getText());

        // Null text should result in null return value
        BodyEvent eventNull = new BodyEvent(null, locator(0, 0));
        assertNull(eventNull.getText());
    }
}
