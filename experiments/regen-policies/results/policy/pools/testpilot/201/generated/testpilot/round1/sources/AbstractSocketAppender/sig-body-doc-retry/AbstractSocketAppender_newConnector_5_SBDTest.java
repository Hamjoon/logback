package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SocketAppender;
import ch.qos.logback.core.net.SocketConnector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBDTest {

    /**
     * Concrete subclass of {@link SocketAppender} that simply exposes the
     * protected {@code newConnector} method for testing purposes.
     */
    private static class TestAppender extends SocketAppender<Object> {

        /**
         * Delegates to the protected {@code newConnector} method defined in
         * {@link AbstractSocketAppender}.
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
        // Arrange
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L; // 1 second
        long retryDelay = 2_000L;   // 2 seconds

        TestAppender appender = new TestAppender();

        // Act
        SocketConnector connector = appender.createConnector(address, port, initialDelay, retryDelay);

        // Assert that the concrete implementation is the expected inner class
        String connectorClassName = connector.getClass().getName();
        assertTrue("Connector should be an instance of DefaultSocketConnector",
                connectorClassName.endsWith("$DefaultSocketConnector"));

        // Assert internal state via reflection
        Class<?> cls = connector.getClass();

        Field addressField = cls.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address should match the one supplied", address, addressField.get(connector));

        Field portField = cls.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port should match the one supplied", port, portField.getInt(connector));

        Field initialDelayField = cls.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        assertEquals("Initial delay should match the one supplied", initialDelay, initialDelayField.getLong(connector));

        Field retryDelayField = cls.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay should match the one supplied", retryDelay, retryDelayField.getLong(connector));
    }
}
