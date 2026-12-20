package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.InetAddress;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code newConnector} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        TestAppender() {
            // Minimal configuration – the superclass does not require any
            // specific fields for the purpose of this test.
        }

        @Override
        public void start() {
            // No‑op – not needed for the test.
        }

        @Override
        public void stop() {
            // No‑op – not needed for the test.
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        public SocketConnector callNewConnector(InetAddress address,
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
        long initialDelay = 1_000L;   // 1 second
        long retryDelay = 2_000L;     // 2 seconds

        TestAppender appender = new TestAppender();

        // Act – invoke the method under test
        SocketConnector connector = appender.callNewConnector(address, port, initialDelay, retryDelay);

        // Assert – basic contract
        assertNotNull("Connector must not be null", connector);
        assertTrue("Connector must be an instance of DefaultSocketConnector",
                connector instanceof AbstractSocketAppender.DefaultSocketConnector);

        // Use reflection to verify that the internal state matches the arguments
        Class<?> cls = connector.getClass();

        Field addressField = cls.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address must be stored correctly", address, addressField.get(connector));

        Field portField = cls.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port must be stored correctly", port, portField.getInt(connector));

        Field initialDelayField = cls.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        assertEquals("Initial delay must be stored correctly", initialDelay, initialDelayField.getLong(connector));

        Field retryDelayField = cls.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay must be stored correctly", retryDelay, retryDelayField.getLong(connector));
    }
}
