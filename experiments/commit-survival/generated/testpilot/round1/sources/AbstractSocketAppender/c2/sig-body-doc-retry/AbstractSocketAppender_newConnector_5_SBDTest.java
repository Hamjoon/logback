package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SocketAppender;
import java.net.InetAddress;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code newConnector}
     * method for testing.  Extending {@link SocketAppender} (a concrete
     * implementation of {@link AbstractSocketAppender}) avoids the need to
     * implement the abstract {@code getPST()} method that {@code AbstractSocketAppender}
     * declares.
     */
    private static class TestAppender<E> extends SocketAppender<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public void start() {
            // No‑op – not needed for this test.
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test.
        }

        /**
         * Exposes the protected {@code newConnector} method so the test can
         * verify the concrete {@link DefaultSocketConnector} that is created.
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
        // Arrange – input parameters
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L; // 1 second
        long retryDelay = 2_000L;   // 2 seconds

        // Act – obtain a connector via the protected method
        TestAppender<Object> appender = new TestAppender<>();
        SocketConnector connector = appender.createConnector(address, port, initialDelay, retryDelay);

        // Assert – correct concrete type
        assertNotNull("Connector should not be null", connector);
        assertTrue("Connector should be an instance of DefaultSocketConnector",
                connector instanceof DefaultSocketConnector);

        // Use reflection to verify that the internal state matches the arguments
        Class<?> cls = connector.getClass();

        Field addressField = cls.getDeclaredField("address");
        addressField.setAccessible(true);
        Object addressValue = addressField.get(connector);
        assertEquals("Address field should match the supplied address", address, addressValue);

        Field portField = cls.getDeclaredField("port");
        portField.setAccessible(true);
        int portValue = (int) portField.get(connector);
        assertEquals("Port field should match the supplied port", port, portValue);

        Field initialDelayField = cls.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        long initialDelayValue = (long) initialDelayField.get(connector);
        assertEquals("InitialDelay field should match the supplied value", initialDelay, initialDelayValue);

        Field retryDelayField = cls.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        long retryDelayValue = (long) retryDelayField.get(connector);
        assertEquals("RetryDelay field should match the supplied value", retryDelay, retryDelayValue);
    }
}
