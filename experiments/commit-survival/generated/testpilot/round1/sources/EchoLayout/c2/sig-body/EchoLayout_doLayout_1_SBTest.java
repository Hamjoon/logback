package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayout_doLayout_1_SBTest {

    @Test
    public void testDoLayout() {
        // Arrange: create an EchoLayout for String events
        EchoLayout<String> layout = new EchoLayout<>();

        // Act: invoke doLayout with a sample event
        String event = "sample-event";
        String result = layout.doLayout(event);

        // Assert: the result should be the event followed by the line separator
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertEquals("EchoLayout should return the event plus a line separator", expected, result);
    }
}
