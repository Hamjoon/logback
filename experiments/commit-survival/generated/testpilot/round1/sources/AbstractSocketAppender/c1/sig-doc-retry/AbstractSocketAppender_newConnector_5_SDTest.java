package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PostProcessor;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SDTest {

    /**
     * Minimal concrete subclass exposing the protected {@code newConnector} method.
     * All abstract methods of {@link AbstractSocketAppender} are implemented with
     * dummy values so the class can be instantiated.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public PostProcessor<Object> getPST() {
            return null;
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        SocketConnector callNewConnector(InetAddress address,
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
        // The default implementation should be a DefaultSocketConnector
        assertEquals("Connector should be an instance of DefaultSocketConnector",
                DefaultSocketConnector.class, connector.getClass());

        // Use reflection to verify that the internal state matches the arguments
        Class<?> cls = connector.getClass();

        Field addressField = cls.getDeclaredField("address");
        addressField.setAccessible(true);
        assertSame("Address field must match the supplied address",
                address, addressField.get(connector));

        Field portField = cls.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port field must match the supplied port",
                port, portField.getInt(connector));

        Field initDelayField = cls.getDeclaredField("initialDelay");
        initDelayField.setAccessible(true);
        assertEquals("InitialDelay field must match the supplied value",
                initialDelay, initDelayField.getLong(connector));

        Field retryDelayField = cls.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("RetryDelay field must match the supplied value",
                retryDelay, retryDelayField.getLong(connector));
    }
}
