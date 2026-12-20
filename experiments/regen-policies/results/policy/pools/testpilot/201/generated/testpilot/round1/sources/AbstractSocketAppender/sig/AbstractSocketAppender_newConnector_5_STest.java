package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.InetAddress;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_STest {

    // Minimal concrete subclass to expose the protected newConnector method
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        // Expose the protected method for testing
        public AbstractSocketAppender.SocketConnector callNewConnector(InetAddress address,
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
        AbstractSocketAppender.SocketConnector connector =
                appender.callNewConnector(address, port, initialDelay, retryDelay);

        // Assert – basic sanity
        assertNotNull("Connector should not be null", connector);
        assertTrue("Connector should be an instance of AbstractSocketAppender.SocketConnector",
                connector instanceof AbstractSocketAppender.SocketConnector);

        // Reflectively verify that the fields were set correctly
        Field addressField = connector.getClass().getDeclaredField("address");
        addressField.setAccessible(true);
        InetAddress actualAddress = (InetAddress) addressField.get(connector);
        assertEquals("Address field should match the supplied InetAddress", address, actualAddress);

        Field portField = connector.getClass().getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = portField.getInt(connector);
        assertEquals("Port field should match the supplied port", port, actualPort);

        Field initDelayField = connector.getClass().getDeclaredField("initialDelay");
        initDelayField.setAccessible(true);
        long actualInitDelay = initDelayField.getLong(connector);
        assertEquals("InitialDelay field should match the supplied value", initialDelay, actualInitDelay);

        Field retryDelayField = connector.getClass().getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        long actualRetryDelay = retryDelayField.getLong(connector);
        assertEquals("RetryDelay field should match the supplied value", retryDelay, actualRetryDelay);
    }
}
