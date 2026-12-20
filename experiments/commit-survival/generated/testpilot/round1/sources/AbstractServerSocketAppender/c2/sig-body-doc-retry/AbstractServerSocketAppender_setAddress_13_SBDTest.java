package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractServerSocketAppender#setAddress(String)}.
 * The original failure was due to the abstract method {@code getPST()} not being
 * implemented in the concrete test appender.  A minimal stub implementation is
 * provided that simply returns {@code null}.
 */
public class AbstractServerSocketAppender_setAddress_13_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * for testing the {@code setAddress} / {@code getAddress} behaviour.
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

        /**
         * Stub implementation of the abstract {@code getPST()} method.
         * The real implementation returns a {@link ProtocolServerTransport},
         * but for the purpose of this unit test a {@code null} value is sufficient.
         */
        @Override
        protected ProtocolServerTransport getPST() {
            return null;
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
