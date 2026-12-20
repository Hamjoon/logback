package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SDTest {

    // Minimal concrete implementation of the abstract class so we can instantiate it.
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }

        // Abstract method introduced in newer Logback versions.
        @Override
        protected ProtocolSocketFactory getPST() {
            // Returning null is acceptable for this test because the socket
            // connection is never actually opened.
            return null;
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify that the default reconnectionDelay is non‑null.
        assertNotNull("Default reconnectionDelay should not be null", appender.getReconnectionDelay());

        // Set a custom reconnectionDelay and verify the getter returns the same value.
        // The Duration class does not have a buildDuration(String) method in the
        // current Logback version, so we construct it directly.
        Duration customDelay = new Duration(5_000L); // 5 seconds in milliseconds
        appender.setReconnectionDelay(customDelay);

        Duration retrievedDelay = appender.getReconnectionDelay();

        // The getter should return the exact instance we set.
        assertSame("Getter should return the same instance set by setter", customDelay, retrievedDelay);
        // Additionally, verify that the duration values match.
        assertEquals("Duration values should match",
                customDelay.getMilliseconds(),
                retrievedDelay.getMilliseconds());
    }
}
