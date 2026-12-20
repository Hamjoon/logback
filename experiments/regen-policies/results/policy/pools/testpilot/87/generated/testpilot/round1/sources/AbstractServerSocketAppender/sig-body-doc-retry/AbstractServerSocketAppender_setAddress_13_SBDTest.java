package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setAddress_13_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * so that we can instantiate it and test the {@code setAddress} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for testing
        }

        @Override
        protected void postProcess(Object event) {
            // No‑op for testing
        }

        @Override
        protected PatternLayoutEncoder getPST() {
            // Not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testSetAddress() {
        TestAppender appender = new TestAppender();

        // Verify that a normal address string is stored correctly
        String address = "127.0.0.1";
        appender.setAddress(address);
        assertEquals("The address should be stored exactly as set", address, appender.getAddress());

        // Verify that setting a null address does not throw and results in a null getter
        appender.setAddress(null);
        assertNull("Getter should return null after setting address to null", appender.getAddress());
    }
}
