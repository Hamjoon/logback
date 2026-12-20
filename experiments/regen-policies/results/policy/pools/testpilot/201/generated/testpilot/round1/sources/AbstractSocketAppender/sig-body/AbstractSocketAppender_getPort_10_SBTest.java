package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBTest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        public String getRemoteHost() {
            // Return a dummy host; the value is irrelevant for the getPort test.
            return "localhost";
        }

        // The superclass (AppenderBase) already provides a no‑arg constructor,
        // so no additional code is required here.
    }

    @Test
    public void testGetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // By default the port field is 0 (its Java default value).
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port should match the value set via setPort()", expectedPort, appender.getPort());
    }
}
