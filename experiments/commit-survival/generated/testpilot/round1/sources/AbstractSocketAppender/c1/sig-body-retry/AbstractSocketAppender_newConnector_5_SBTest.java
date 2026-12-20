package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBTest {

    /**
     * Concrete subclass that simply exposes the protected {@code newConnector} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        /**
         * {@link AbstractSocketAppender} declares an abstract {@code getPST()} method.
         * For the purpose of this test we can safely return {@code null}.
         */
        @Override
        protected Object getPST() {
            return null;
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        public Object callNewConnector(InetAddress address,
                                       int port,
                                       long initialDelay,
                                       long retryDelay) {
            return super.newConnector(address, port, initialDelay, retryDelay);
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – sample parameters
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 500L;
        long retryDelay = 1000L;

        // Act – obtain a connector via the protected method
        TestAppender appender = new TestAppender();
        Object connector = appender.callNewConnector(address, port, initialDelay, retryDelay);

        // Assert – basic sanity checks
        assertNotNull("Connector must not be null", connector);
        // The concrete implementation is the private inner class DefaultSocketConnector
        assertEquals("DefaultSocketConnector", connector.getClass().getSimpleName());

        // Verify that the internal state matches the supplied arguments
        Class<?> implClass = connector.getClass();

        Field addressField = implClass.getDeclaredField("address");
        addressField.setAccessible(true);
        assertSame("Address field must match the supplied value", address, addressField.get(connector));

        Field portField = implClass.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port field must match the supplied value", port, portField.getInt(connector));

        Field initDelayField = implClass.getDeclaredField("initialDelay");
        initDelayField.setAccessible(true);
        assertEquals("Initial delay field must match the supplied value", initialDelay, initDelayField.getLong(connector));

        Field retryDelayField = implClass.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay field must match the supplied value", retryDelay, retryDelayField.getLong(connector));
    }
}
