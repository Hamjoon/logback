package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_SDTest {

    /**
     * Concrete implementation of {@link SSLServerSocketAppenderBase} that
     * overrides the socket creation to avoid opening a real network socket.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we are only interested in the start() behaviour
        }

        @Override
        public String getName() {
            return "TEST_APPENDER";
        }

        /**
         * Prevent real socket creation – return a mock that does nothing.
         */
        @Override
        protected ServerSocket createServerSocket(int port) throws IOException {
            return Mockito.mock(ServerSocket.class);
        }

        /**
         * ServerSocketAppenderBase asks for a remote host for logging; a dummy value is fine.
         */
        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        /**
         * AbstractServerSocketAppender (in this code base) defines an abstract
         * {@code getPST()} method.  The concrete implementation can simply return a
         * placeholder protocol string – the value is not used by the test.
         */
        @Override
        protected String getPST() {
            return "TCP";
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange – a fresh appender with a default (but non‑null) SSL configuration.
        TestAppender appender = new TestAppender();

        // The real SSLServerSocketAppenderBase does not expose a public setter for the
        // SSLConfiguration in this version, so we inject it via reflection.
        SSLConfiguration sslConfig = new SSLConfiguration(); // default config is acceptable for this test
        Field sslCfgField = SSLServerSocketAppenderBase.class.getDeclaredField("sslConfiguration");
        sslCfgField.setAccessible(true);
        sslCfgField.set(appender, sslConfig);

        // Port can be set via the public setter (present in the base class).
        appender.setPort(0); // use an arbitrary port; actual socket creation is mocked

        // Act – invoke the method under test.
        appender.start();

        // Assert – the appender should be started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Retrieve the private serverSocketFactory field via reflection.
        Field factoryField = SSLServerSocketAppenderBase.class.getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);
        assertNotNull("serverSocketFactory must be initialised", factoryObj);
        assertTrue("serverSocketFactory must be of expected type",
                factoryObj instanceof ConfigurableSSLServerSocketFactory);

        ConfigurableSSLServerSocketFactory factory = (ConfigurableSSLServerSocketFactory) factoryObj;

        // The factory must hold the same SSLConfiguration instance that we supplied.
        Field cfgField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        SSLConfiguration cfgInFactory = (SSLConfiguration) cfgField.get(factory);
        assertSame("Factory must contain the SSLConfiguration supplied to the appender",
                sslConfig, cfgInFactory);
    }
}
