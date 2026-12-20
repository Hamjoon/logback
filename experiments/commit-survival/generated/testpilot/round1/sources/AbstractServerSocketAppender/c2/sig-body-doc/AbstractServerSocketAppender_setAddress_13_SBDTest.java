package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setAddress_13_SBDTest {

    /**
     * Minimal concrete implementation of AbstractServerSocketAppender for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        // Expose the protected getter so the test can verify the value.
        @Override
        public String getAddress() {
            return super.getAddress();
        }
    }

    @Test
    public void testSetAddress() {
        TestAppender appender = new TestAppender();

        // Normal non‑null address
        String expected = "192.168.1.100";
        appender.setAddress(expected);
        assertEquals("The address should be stored unchanged", expected, appender.getAddress());

        // Null address should be accepted and returned as null
        appender.setAddress(null);
        assertNull("The address should be null after setting null", appender.getAddress());
    }
}
