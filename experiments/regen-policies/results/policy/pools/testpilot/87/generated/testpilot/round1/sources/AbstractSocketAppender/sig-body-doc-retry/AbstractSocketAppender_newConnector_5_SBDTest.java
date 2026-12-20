package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code newConnector}
     * method for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        /**
         * The abstract method required by {@link AbstractSocketAppender}.
         * The implementation is irrelevant for this test, so we return {@code null}.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }

        /**
         * Delegates to the protected method in {@link AbstractSocketAppender}.
         */
        public SocketConnector createConnector(InetAddress address,
                                                int port,
                                                long initialDelay,
                                                long retryDelay) {
            return super.newConnector(address, port, initialDelay, retryDelay);
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – test data
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L; // 1 second
        long retryDelay = 2_000L;   // 2 seconds

        TestAppender appender = new TestAppender();

        // Act – create the connector via the exposed method
        SocketConnector connector = appender.createConnector(address, port, initialDelay, retryDelay);

        // Assert – basic type checks
        assertNotNull("Connector should not be null", connector);
        // The concrete class is a private inner class named DefaultSocketConnector.
        // We cannot reference it directly, so we verify the simple class name.
        assertEquals("Connector class name should be DefaultSocketConnector",
                "DefaultSocketConnector", connector.getClass().getSimpleName());

        // Assert – internal state matches the supplied arguments
        // DefaultSocketConnector stores the values in private fields; we read them via reflection.
        Class<?> cls = connector.getClass();

        Field addressField = cls.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address should be the one supplied", address, addressField.get(connector));

        Field portField = cls.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port should be the one supplied", port, portField.getInt(connector));

        Field initialDelayField = cls.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        assertEquals("Initial delay should be the one supplied", initialDelay, initialDelayField.getLong(connector));

        Field retryDelayField = cls.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay should be the one supplied", retryDelay, retryDelayField.getLong(connector));
    }
}
