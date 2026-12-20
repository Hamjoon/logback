package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_STest {

    // Minimal concrete implementation of the abstract class
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void startServer() {
            // No‑op for testing
        }

        @Override
        protected void stopServer() {
            // No‑op for testing
        }
    }

    @Test
    public void testGetAddress() {
        TestAppender appender = new TestAppender();

        // By default the address should be null
        assertNull("Address should be null before it is set", appender.getAddress());

        // Set a specific address and verify that getAddress returns it
        String expected = "127.0.0.1";
        appender.setAddress(expected);
        assertEquals("getAddress should return the value set via setAddress", expected, appender.getAddress());
    }
}
