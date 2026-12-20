package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BodyEvent_getText_1_SDTest {

    @Test
    public void testGetText() {
        // 1. Trailing spaces are trimmed, leading spaces are preserved
        BodyEvent ev1 = new BodyEvent("  hello world   ");
        String txt1 = ev1.getText();
        assertThat(txt1, is("  hello world"));
        assertEquals("  hello world".length(), txt1.length());

        // 2. When there are no trailing spaces the original text is returned unchanged
        BodyEvent ev2 = new BodyEvent("noTrailing");
        assertEquals("noTrailing", ev2.getText());

        // 3. A string consisting only of whitespace becomes an empty string
        BodyEvent ev3 = new BodyEvent("   ");
        assertEquals("", ev3.getText());

        // 4. A null body yields a null result
        BodyEvent ev4 = new BodyEvent(null);
        assertNull(ev4.getText());
    }
}
