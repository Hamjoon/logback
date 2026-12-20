package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SocketAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SDTest {

    /**
     * Minimal concrete implementation that simply extends the already‑concrete
     * {@link SocketAppender}.  This gives us a non‑abstract class that inherits the
     * protected {@code newConnector} method we want to test without having to
     * implement any of the abstract members of {@link AbstractSocketAppender}.
     */
    private static class TestAppender extends SocketAppender {
        public TestAppender() {
            super();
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
        // The return type of newConnector is a package‑private inner class, so we capture it as Object.
        Object connector = appender.newConnector(address, port, initialDelay, retryDelay);

        // Assert – the returned instance must be a DefaultSocketConnector with the supplied values
        assertNotNull("Connector should not be null", connector);
        assertEquals("Connector should be a DefaultSocketConnector",
                "DefaultSocketConnector",
                connector.getClass().getSimpleName());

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
