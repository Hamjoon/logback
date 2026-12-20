package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SDTest {

    // Minimal concrete implementation of AbstractSocketAppender for testing purposes
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        public String getRemoteHost() {
            // Return a dummy host; the value is irrelevant for the getPort test
            return "localhost";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behavior
        }

        // The abstract method getPST() must be implemented; its contract is not relevant for this test.
        @Override
        public String getPST() {
            // Return a placeholder value; the test does not depend on it.
            return null;
        }
    }

    @Test
    public void testGetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // Set a specific port value
        int expectedPort = 54321;
        appender.setPort(expectedPort);

        // Verify that getPort() returns the value that was set
        assertEquals(
                "The port returned by getPort() should match the value set via setPort()",
                expectedPort,
                appender.getPort()
        );
    }
}
