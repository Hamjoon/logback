package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test class for {@link AbstractServerSocketAppender#getAddress()}.
 * <p>
 * The original test failed because {@link AbstractServerSocketAppender} defines an
 * additional abstract method {@code getPST()} that was not implemented in the
 * minimal concrete subclass used for testing.  This implementation provides a
 * stub for that method (returning {@code null}) so the subclass is no longer
 * abstract and the test can compile and run.
 * </p>
 */
public class AbstractServerSocketAppender_getAddress_12_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code getAddress()} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }

        /**
         * {@link AbstractServerSocketAppender} declares this abstract method.
         * For the purpose of this test a simple stub returning {@code null}
         * is sufficient.
         */
        @Override
        protected ProtocolServerThread getPST() {
            return null;
        }
    }

    @Test
    public void testGetAddress() {
        TestAppender appender = new TestAppender();

        // By default the address should be null
        assertNull("Address should be null before it is set", appender.getAddress());

        // Set a non‑null address and verify it is returned correctly
        String expected = "127.0.0.1";
        appender.setAddress(expected);
        assertEquals("Address should match the value set via setAddress()", expected, appender.getAddress());

        // Setting the address to null should result in a null return value
        appender.setAddress(null);
        assertNull("Address should be null after being set to null", appender.getAddress());
    }
}
