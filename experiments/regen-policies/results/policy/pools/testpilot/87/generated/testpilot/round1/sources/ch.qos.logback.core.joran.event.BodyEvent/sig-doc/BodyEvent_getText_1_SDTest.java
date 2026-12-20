package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SDTest {

    @Test
    public void testGetText() {
        // trailing spaces should be removed
        BodyEvent event1 = new BodyEvent("hello   ");
        assertEquals("hello", event1.getText());

        // leading spaces must be preserved
        BodyEvent event2 = new BodyEvent("   hello");
        assertEquals("   hello", event2.getText());

        // both leading and trailing spaces: only trailing are trimmed
        BodyEvent event3 = new BodyEvent("  hello  ");
        assertEquals("  hello", event3.getText());

        // no spaces at all
        BodyEvent event4 = new BodyEvent("world");
        assertEquals("world", event4.getText());

        // empty string should stay empty
        BodyEvent event5 = new BodyEvent("");
        assertEquals("", event5.getText());

        // string consisting only of spaces should become empty after trimming trailing spaces
        BodyEvent event6 = new BodyEvent("   ");
        assertEquals("", event6.getText());
    }
}
