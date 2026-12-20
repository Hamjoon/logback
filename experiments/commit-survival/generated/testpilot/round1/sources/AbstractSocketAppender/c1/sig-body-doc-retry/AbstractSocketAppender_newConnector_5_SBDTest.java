package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * provides the required abstract method implementations with dummy values.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // -----------------------------------------------------------------
        // Abstract methods that must be implemented – signatures match the
        // version of Logback used in the test suite.
        // -----------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public Duration getReconnectionDelay() {
            return Duration.buildByMilliseconds(0);
        }

        @Override
        public Duration getConnectionTimeout() {
            return Duration.buildByMilliseconds(0);
        }

        // In the current Logback version the method is called {@code isSsl()}
        // (not {@code getSsl()}), so we implement that name.
        @Override
        public boolean isSsl() {
            return false;
        }

        @Override
        public javax.net.ssl.SSLContext getSslContext() {
            return null;
        }

        @Override
        public javax.net.ssl.SSLParameters getSslParameters() {
            return null;
        }

        @Override
        public javax.net.ssl.HostnameVerifier getSslHostnameVerifier() {
            return null;
        }

        // New abstract method introduced in recent Logback releases.
        @Override
        public ProtocolSupportType getPST() {
            // For the purpose of this test any value is acceptable.
            return ProtocolSupportType.TCP;
        }

        // -----------------------------------------------------------------
        // The remaining methods of AbstractSocketAppender are concrete, so we
        // do not need to override them.  Keeping the class non‑abstract allows
        // us to instantiate it in the test.
        // -----------------------------------------------------------------
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – create test data
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 100L;
        long retryDelay = 200L;

        // Act – invoke the protected method via a concrete subclass
        TestSocketAppender appender = new TestSocketAppender();
        SocketConnector connector = appender.newConnector(address, port, initialDelay, retryDelay);

        // Assert – type
        assertTrue("Connector should be an instance of DefaultSocketConnector",
                connector instanceof DefaultSocketConnector);

        // Assert – internal state via reflection (fields are package‑private in DefaultSocketConnector)
        Class<?> clazz = connector.getClass();

        Field addressField = clazz.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address should match the one supplied", address, addressField.get(connector));

        Field portField = clazz.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port should match the one supplied", port, portField.getInt(connector));

        Field initialDelayField = clazz.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        assertEquals("Initial delay should match the one supplied", initialDelay, initialDelayField.getLong(connector));

        Field retryDelayField = clazz.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay should match the one supplied", retryDelay, retryDelayField.getLong(connector));
    }
}
