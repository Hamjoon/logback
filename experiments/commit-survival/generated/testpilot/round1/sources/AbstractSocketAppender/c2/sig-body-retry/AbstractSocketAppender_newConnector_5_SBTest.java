package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender} that
     * simply satisfies the abstract contract so that we can invoke the
     * protected {@code newConnector} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        /**
         * {@link AbstractSocketAppender} requires subclasses to provide an
         * {@link Encoder}. For the purpose of this test the encoder is not
         * used, so we can safely return {@code null}.
         */
        @Override
        protected Encoder<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – create the test appender and the parameters for the connector
        TestAppender appender = new TestAppender();
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L; // 1 second
        long retryDelay = 2_000L;   // 2 seconds

        // Act – invoke the protected method (accessible because the test lives in the same package)
        SocketConnector connector = appender.newConnector(address, port, initialDelay, retryDelay);

        // Assert – the returned object must be a DefaultSocketConnector
        assertNotNull("Connector should not be null", connector);
        assertTrue("Connector should be an instance of DefaultSocketConnector",
                connector instanceof DefaultSocketConnector);

        // Use reflection to verify that the internal state matches the supplied arguments
        Class<?> cls = connector.getClass();

        Field addressField = cls.getDeclaredField("address");
        addressField.setAccessible(true);
        InetAddress actualAddress = (InetAddress) addressField.get(connector);
        assertEquals("Address should be stored correctly", address, actualAddress);

        Field portField = cls.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(connector);
        assertEquals("Port should be stored correctly", port, actualPort);

        Field initialDelayField = cls.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        long actualInitialDelay = (long) initialDelayField.get(connector);
        assertEquals("Initial delay should be stored correctly", initialDelay, actualInitialDelay);

        Field retryDelayField = cls.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        long actualRetryDelay = (long) retryDelayField.get(connector);
        assertEquals("Retry delay should be stored correctly", retryDelay, actualRetryDelay);
    }
}
