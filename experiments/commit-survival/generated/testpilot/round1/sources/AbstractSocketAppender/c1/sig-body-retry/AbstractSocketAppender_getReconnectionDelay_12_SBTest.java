package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SBTest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            // a dummy host – the actual value is irrelevant for the reconnection‑delay tests
            return "localhost";
        }

        @Override
        public int getPort() {
            // a dummy port – the actual value is irrelevant for the reconnection‑delay tests
            return 0;
        }

        // In the current Logback version the abstract method is named getPST()
        // (it returns the protocol used by the socket appender).  For the purpose of
        // this test we can safely return null.
        @Override
        public Protocol getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the reconnectionDelay behaviour
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        TestAppender appender = new TestAppender();

        // Verify that the default value is null (as defined in AbstractSocketAppender)
        assertNull("Default reconnectionDelay should be null", appender.getReconnectionDelay());

        // Set a specific reconnection delay and verify the getter returns the same instance
        Duration fiveSeconds = Duration.valueOf("5 seconds");
        appender.setReconnectionDelay(fiveSeconds);
        assertSame("Getter should return the exact Duration instance set via setter",
                fiveSeconds, appender.getReconnectionDelay());

        // Change the value and verify the getter reflects the new value
        Duration tenSeconds = Duration.valueOf("10 seconds");
        appender.setReconnectionDelay(tenSeconds);
        assertSame("Getter should reflect the most recently set Duration",
                tenSeconds, appender.getReconnectionDelay());

        // Setting the delay to null should be reflected by the getter
        appender.setReconnectionDelay(null);
        assertNull("Getter should return null after setting reconnectionDelay to null",
                appender.getReconnectionDelay());
    }
}
