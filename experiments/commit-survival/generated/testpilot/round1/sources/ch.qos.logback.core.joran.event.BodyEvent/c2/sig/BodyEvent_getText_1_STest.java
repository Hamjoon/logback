package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // Regular non‑empty string
        String sample = "Sample text with <tags> & symbols";
        BodyEvent event = new BodyEvent(sample);
        assertEquals("The text returned by getText() should match the constructor argument",
                     sample, event.getText());

        // Empty string
        BodyEvent emptyEvent = new BodyEvent("");
        assertEquals("Empty string should be returned unchanged", "", emptyEvent.getText());

        // Whitespace‑only string
        String whitespace = "   \t\n";
        BodyEvent wsEvent = new BodyEvent(whitespace);
        assertEquals("Whitespace string should be preserved", whitespace, wsEvent.getText());
    }
}
