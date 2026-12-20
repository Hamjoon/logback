package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that the
     * protected {@code newConnector} method can be invoked from the test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected String getRemoteHostStr() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – create a concrete appender and the parameters for the connector
        TestAppender appender = new TestAppender();
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L; // 1 second
        long retryDelay = 2_000L;   // 2 seconds

        // Act – invoke the protected method (visible because the test lives in the same package)
        AbstractSocketAppender.SocketConnector connector =
                appender.newConnector(address, port, initialDelay, retryDelay);

        // Assert – the returned instance must be a DefaultSocketConnector with the supplied values
        assertNotNull("Connector should not be null", connector);
        assertTrue("Connector should be an instance of SocketConnector",
                connector instanceof AbstractSocketAppender.SocketConnector);
        assertEquals("Connector should be a DefaultSocketConnector",
                DefaultSocketConnector.class.getName(),
                connector.getClass().getName());

        // Use reflection to verify the internal state of the DefaultSocketConnector
        Class<?> clazz = connector.getClass();

        Field addressField = clazz.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address field should match the supplied address",
                address, addressField.get(connector));

        Field portField = clazz.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port field should match the supplied port",
                port, portField.getInt(connector));

        Field initialDelayField = clazz.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        assertEquals("Initial delay field should match the supplied value",
                initialDelay, initialDelayField.getLong(connector));

        Field retryDelayField = clazz.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay field should match the supplied value",
                retryDelay, retryDelayField.getLong(connector));
    }
}
