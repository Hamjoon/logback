package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.InetAddress;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class AbstractSocketAppender_newConnector_5_STest {

    // Concrete subclass that simply exposes the protected newConnector method
    private static class TestSocketAppender extends AbstractSocketAppender<String> {
        @Override
        protected void append(String eventObject) {
            // no‑op for testing
        }

        public AbstractSocketAppender.SocketConnector createConnector(InetAddress address,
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

        TestSocketAppender appender = new TestSocketAppender();

        // Act – invoke the protected method via the public wrapper
        AbstractSocketAppender.SocketConnector connector =
                appender.createConnector(address, port, initialDelay, retryDelay);

        // Assert – basic sanity checks
        assertNotNull("Connector should not be null", connector);
        assertThat(connector, instanceOf(AbstractSocketAppender.SocketConnector.class));

        // Use reflection to verify that the constructor correctly stored the arguments
        Field addressField = connector.getClass().getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address field should match", address, addressField.get(connector));

        Field portField = connector.getClass().getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port field should match", port, portField.getInt(connector));

        Field initDelayField = connector.getClass().getDeclaredField("initialDelay");
        initDelayField.setAccessible(true);
        assertEquals("Initial delay field should match", initialDelay, initDelayField.getLong(connector));

        Field retryDelayField = connector.getClass().getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay field should match", retryDelay, retryDelayField.getLong(connector));

        // The thread name is set in the constructor – verify it contains address and port
        String threadName = connector.getName();
        assertTrue("Thread name should contain the address",
                threadName.contains(address.getHostAddress()));
        assertTrue("Thread name should contain the port",
                threadName.contains(String.valueOf(port)));
    }
}
