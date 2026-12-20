package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SDTest {

    @Test
    public void testGetText() {
        // Text with leading, internal and trailing spaces – only trailing spaces should be removed
        BodyEvent eventWithTrailing = new BodyEvent("  leading and internal   spaces   ");
        String trimmed = eventWithTrailing.getText();
        assertEquals("  leading and internal   spaces", trimmed);

        // Text without any trailing spaces – should be returned unchanged
        BodyEvent eventWithoutTrailing = new BodyEvent("noTrailingSpaces");
        assertEquals("noTrailingSpaces", eventWithoutTrailing.getText());

        // Text that consists solely of spaces – should become an empty string after trimming
        BodyEvent eventOnlySpaces = new BodyEvent("     ");
        assertEquals("", eventOnlySpaces.getText());

        // Null text – getText should return null (defensive check)
        BodyEvent eventNull = new BodyEvent(null);
        assertNull(eventNull.getText());
    }
}
