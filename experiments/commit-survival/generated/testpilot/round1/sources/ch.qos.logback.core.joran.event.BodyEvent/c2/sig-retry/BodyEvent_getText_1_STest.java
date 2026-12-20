package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_STest {

    /**
     * Minimal {@link Locator} implementation used only for testing purposes.
     * All methods return neutral/default values because the {@link BodyEvent}
     * under test does not depend on any locator information for the
     * {@code getText()} behavior.
     */
    private static class DummyLocator implements Locator {
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return -1; }
        @Override public int getColumnNumber() { return -1; }
    }

    @Test
    public void testGetText() {
        // Regular non‑empty string
        String sample = "Sample text with <tags> & symbols";
        BodyEvent event = new BodyEvent(sample, new DummyLocator());
        assertEquals(
                "The text returned by getText() should match the constructor argument",
                sample,
                event.getText()
        );

        // Empty string
        BodyEvent emptyEvent = new BodyEvent("", new DummyLocator());
        assertEquals("Empty string should be returned unchanged", "", emptyEvent.getText());

        // Whitespace‑only string
        String whitespace = "   \t\n";
        BodyEvent wsEvent = new BodyEvent(whitespace, new DummyLocator());
        assertEquals("Whitespace string should be preserved", whitespace, wsEvent.getText());
    }
}
