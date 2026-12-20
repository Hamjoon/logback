package ch.qos.logback.core.net.server;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_SDTest {

    /**
     * A minimal concrete subclass that lets us observe the {@link ServerSocket}
     * created by {@code SSLServerSocketAppenderBase#start()} without opening a real
     * network socket.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {
        private ServerSocket createdSocket;

        @Override
        protected ServerSocket createServerSocket(int port) throws IOException {
            // Return a Mockito mock so no real socket is opened.
            createdSocket = Mockito.mock(ServerSocket.class);
            return createdSocket;
        }

        /**
         * The abstract {@code getPST()} method from {@link ServerSocketAppenderBase}
         * must be implemented.  For the purpose of this test the encoder is not
         * used, so we simply return {@code null}.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }

        ServerSocket getCreatedSocket() {
            return createdSocket;
        }
    }

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – build a concrete appender and give it a (dummy) SSL config.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Use an arbitrary (ephemeral) port – the real socket is mocked.
        appender.setPort(0);

        // Provide a minimal SSLConfiguration.  The values are not used because
        // the underlying ServerSocket is mocked, but the presence of the config
        // forces SSLServerSocketAppenderBase to create a ConfigurableSSLServerSocketFactory.
        SSLConfiguration sslConfig = new SSLConfiguration();

        // The SSLConfiguration expects a KeyStoreFactoryBean, not a plain String.
        KeyStoreFactoryBean ksFactory = Mockito.mock(KeyStoreFactoryBean.class);
        sslConfig.setKeyStore(ksFactory);
        // Password is optional for this test; we omit it.

        appender.setSsl(sslConfig);

        // --------------------------------------------------------------------
        // Act – start the appender.
        // --------------------------------------------------------------------
        appender.start();

        // --------------------------------------------------------------------
        // Assert – the appender should be started, a ServerSocket should have
        // been created, and the internal ServerSocketFactory must be an
        // instance of ConfigurableSSLServerSocketFactory (i.e. SSL was wired).
        // --------------------------------------------------------------------
        assertTrue("Appender should be started", appender.isStarted());

        assertNotNull("A ServerSocket should have been created", appender.getCreatedSocket());

        // The ServerSocketFactory field is declared in the superclass
        // (ServerSocketAppenderBase).  Use reflection to obtain it.
        Field factoryField = SSLServerSocketAppenderBase.class
                .getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object factory = factoryField.get(appender);

        assertThat("Factory must be a ConfigurableSSLServerSocketFactory",
                factory, instanceOf(ConfigurableSSLServerSocketFactory.class));
    }
}
