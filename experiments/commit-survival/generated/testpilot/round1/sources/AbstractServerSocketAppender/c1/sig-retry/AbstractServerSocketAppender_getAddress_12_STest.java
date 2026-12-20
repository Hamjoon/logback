package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_STest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the address handling logic.
        }

        // The abstract method required by AbstractServerSocketAppender.
        @Override
        protected PatternLayoutEncoder getPST() {
            // For the purpose of this test the encoder is not needed.
            return null;
        }
    }

    @Test
    public void testGetAddress() {
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // By default the address should be null.
        assertNull("Address should be null before it is set", appender.getAddress());

        // Set a concrete address and verify that getAddress returns the same value.
        String expected = "127.0.0.1";
        appender.setAddress(expected);
        assertEquals("getAddress should return the value set via setAddress", expected, appender.getAddress());

        // Setting the address to null should reset it to null.
        appender.setAddress(null);
        assertNull("Address should be null after being set to null", appender.getAddress());
    }
}
