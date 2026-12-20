package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete subclass of AbstractSocketAppender for testing.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            public void start() {
                // No‑op for the test.
            }

            @Override
            public void stop() {
                // No‑op for the test.
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op for the test.
            }

            @Override
            public String getRemoteHost() {
                return null;
            }

            @Override
            public void setRemoteHost(String host) {
                // No‑op for the test.
            }
        };

        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("getPort should return the port that was set", expectedPort, appender.getPort());
    }
}
