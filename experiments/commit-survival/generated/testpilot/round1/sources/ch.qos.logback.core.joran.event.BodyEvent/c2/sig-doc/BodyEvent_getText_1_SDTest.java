package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SDTest {

    @Test
    public void testGetText() {
        // Text with leading and trailing spaces – only trailing spaces should be removed
        BodyEvent eventWithSpaces = new BodyEvent("  hello world   ", 1, 2);
        String trimmed = eventWithSpaces.getText();
        assertEquals("  hello world", trimmed);

        // Text without trailing spaces should be returned unchanged
        BodyEvent eventNoTrailing = new BodyEvent("foo", 0, 0);
        assertEquals("foo", eventNoTrailing.getText());

        // Null text should result in null return value
        BodyEvent eventNull = new BodyEvent(null, 0, 0);
        assertNull(eventNull.getText());
    }
}
