package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_STest {

    /**
     * Minimal concrete subclass that:
     * <ul>
     *   <li>provides the required abstract methods,</li>
     *   <li>exposes the protected {@code newConnector} method via a public wrapper that returns {@code Object}
     *       (the concrete inner class is not visible outside {@code AbstractSocketAppender}),</li>
     *   <li>does not start any real networking – the test only inspects the created object via reflection.</li>
     * </ul>
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        // The abstract method that the current version of AbstractSocketAppender declares.
        // Its concrete type is not relevant for this test, so we simply return null.
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }

        /**
         * Wrapper around the protected {@code newConnector} method.
         *
         * @return the newly created connector instance (as {@code Object} because the
         *         concrete inner class is not visible to the test code)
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
        // Arrange
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 8080;
        long initialDelay = 123L;
        long retryDelay = 456L;
        TestAppender appender = new TestAppender();

        // Act
        Object connector = appender.callNewConnector(address, port, initialDelay, retryDelay);

        // Assert – basic sanity
        assertNotNull("Connector should not be null", connector);

        // The concrete class is a non‑public inner class named "SocketConnector".
        // Verify that we indeed received an instance of that class.
        Class<?> connectorClass = connector.getClass();
        assertTrue("Connector should be an instance of the expected inner class",
                connectorClass.getSimpleName().equals("SocketConnector")
                        || connectorClass.getName().endsWith("$SocketConnector"));

        // Reflectively verify that the fields were set correctly
        Field addressField = connectorClass.getDeclaredField("address");
        addressField.setAccessible(true);
        InetAddress actualAddress = (InetAddress) addressField.get(connector);
        assertEquals("Address field should match the supplied InetAddress", address, actualAddress);

        Field portField = connectorClass.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = portField.getInt(connector);
        assertEquals("Port field should match the supplied port", port, actualPort);

        Field initDelayField = connectorClass.getDeclaredField("initialDelay");
        initDelayField.setAccessible(true);
        long actualInitDelay = initDelayField.getLong(connector);
        assertEquals("InitialDelay field should match the supplied value", initialDelay, actualInitDelay);

        Field retryDelayField = connectorClass.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        long actualRetryDelay = retryDelayField.getLong(connector);
        assertEquals("RetryDelay field should match the supplied value", retryDelay, actualRetryDelay);
    }
}
