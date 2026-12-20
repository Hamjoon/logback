package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractServerSocketAppender#setAddress(String)}.
 */
public class AbstractServerSocketAppender_setAddress_13_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that supplies dummy implementations for the abstract methods.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for test
        }

        @Override
        protected void stopServer() {
            // no‑op for test
        }

        /**
         * The abstract {@code getPST()} method (Protocol Server Thread) is not
         * needed for this test, so we simply return {@code null}.
         */
        @Override
        protected ProtocolServerThread getPST() {
            return null;
        }

        // The {@code start()} and {@code stop()} methods are already concrete
        // in {@link AppenderBase}, so we do not need to override them here.
    }

    @Test
    public void testSetAddress() throws Exception {
        // Create the concrete test appender.
        AbstractServerSocketAppender<Object> appender = new TestAppender();

        // Initially the address field should be null.
        assertNull(getAddressField(appender));

        // Set a test address.
        String testAddress = "127.0.0.1";
        appender.setAddress(testAddress);

        // Verify that the internal 'address' field now holds the supplied value.
        assertEquals(testAddress, getAddressField(appender));
    }

    /**
     * Helper that uses reflection to read the private {@code address} field from
     * {@link AbstractServerSocketAppender}.
     */
    private String getAddressField(AbstractServerSocketAppender<?> appender) throws Exception {
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        return (String) addressField.get(appender);
    }
}
