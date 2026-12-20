package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayout_doLayout_1_STest {

    @Test
    public void testDoLayout() {
        // Create an EchoLayout for String events
        EchoLayout<String> layout = new EchoLayout<>();

        // 1. When the layout is not started, doLayout should still echo the event
        String payload = "first message";
        String expectedNotStarted = payload + CoreConstants.LINE_SEPARATOR;
        String resultNotStarted = layout.doLayout(payload);
        assertEquals("Layout not started should still echo the event with a line separator",
                expectedNotStarted, resultNotStarted);

        // Start the layout
        layout.start();
        assertTrue("Layout should be started", layout.isStarted());

        // 2. Null event should yield an empty string
        String resultNull = layout.doLayout(null);
        assertEquals("Null event should produce empty string",
                CoreConstants.EMPTY_STRING, resultNull);

        // 3. Normal event should be echoed back with a line separator
        String normalPayload = "Hello, Logback!";
        String expected = normalPayload + CoreConstants.LINE_SEPARATOR;
        String result = layout.doLayout(normalPayload);
        assertEquals("EchoLayout should return the event string followed by a line separator",
                expected, result);
    }
}
