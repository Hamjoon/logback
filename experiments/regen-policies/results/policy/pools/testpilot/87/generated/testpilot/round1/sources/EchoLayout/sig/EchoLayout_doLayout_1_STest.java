package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayout_doLayout_1_STest {

    @Test
    public void testDoLayout() {
        // Create an EchoLayout for String events
        EchoLayout<String> layout = new EchoLayout<>();

        // 1. When the layout is not started, doLayout must return an empty string
        String resultNotStarted = layout.doLayout("first message");
        assertEquals("Layout not started should produce empty string",
                CoreConstants.EMPTY_STRING, resultNotStarted);

        // Start the layout
        layout.start();
        assertTrue("Layout should be started", layout.isStarted());

        // 2. Null event should also yield an empty string
        String resultNull = layout.doLayout(null);
        assertEquals("Null event should produce empty string",
                CoreConstants.EMPTY_STRING, resultNull);

        // 3. Normal event should be echoed back with a line separator
        String payload = "Hello, Logback!";
        String expected = payload + CoreConstants.LINE_SEPARATOR;
        String result = layout.doLayout(payload);
        assertEquals("EchoLayout should return the event string followed by a line separator",
                expected, result);
    }
}
