package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PostProcessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * invoke the protected {@code newConnector} method.
     */
    private static class MinimalAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public PostProcessor<Object> getPST() {
            // No post‑processor needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for the test
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – input parameters for the connector
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 100L;
        long retryDelay = 200L;

        MinimalAppender appender = new MinimalAppender();

        // Act – create the connector via the protected method
        Thread connector = appender.newConnector(address, port, initialDelay, retryDelay);

        // Assert – basic sanity checks
        assertNotNull("Connector should not be null", connector);
        assertTrue("Connector should be a Thread", connector instanceof Thread);

        // Use reflection to verify that the internal fields have been set correctly
        Class<?> connectorClass = connector.getClass();

        Field addressField = connectorClass.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address field should match the supplied value",
                address, addressField.get(connector));

        Field portField = connectorClass.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port field should match the supplied value",
                port, portField.getInt(connector));

        Field initialDelayField = connectorClass.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        assertEquals("Initial delay field should match the supplied value",
                initialDelay, initialDelayField.getLong(connector));

        Field retryDelayField = connectorClass.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay field should match the supplied value",
                retryDelay, retryDelayField.getLong(connector));

        // The connector should be inactive immediately after construction
        Field activeField = connectorClass.getDeclaredField("active");
        activeField.setAccessible(true);
        assertFalse("Connector should not be active after construction", activeField.getBoolean(connector));
    }
}
