package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;

import javax.net.SocketFactory;
import java.lang.reflect.Method;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSocketFactory_1_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}.
     * The generic type parameter is {@code Object} because the tests do not
     * depend on any specific logging event type.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0; // dummy – we never actually open a socket in this test
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null; // not used for this test
        }

        /**
         * {@link AbstractSSLSocketAppender} inherits an abstract {@code getPST()}
         * method (PST = PatternLayoutEncoder).  For the purpose of this test the
         * encoder is irrelevant, so we simply return {@code null}.
         */
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testGetSocketFactory() throws Exception {
        // Arrange – create the appender and configure SSL
        TestAppender appender = new TestAppender();

        SSLConfiguration sslConfig = new SSLConfiguration();
        // No explicit trust/store configuration is required for this unit‑test;
        // we only need to verify that the same SSLConfiguration instance is
        // propagated to the socket factory.
        appender.setSsl(sslConfig);

        // Act – start the appender which initialises the socketFactory field
        appender.start();

        // Use reflection to call the protected getSocketFactory() method
        Method getSocketFactoryMethod = AbstractSSLSocketAppender.class
                .getDeclaredMethod("getSocketFactory");
        getSocketFactoryMethod.setAccessible(true);
        SocketFactory socketFactory = (SocketFactory) getSocketFactoryMethod.invoke(appender);

        // Assert – the returned factory is the one created during start()
        assertNotNull("SocketFactory must not be null after start()", socketFactory);
        assertTrue("SocketFactory should be an instance of ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);

        // Verify that the factory holds the SSLConfiguration we supplied.
        // The ConfigurableSSLSocketFactory class does not expose a public getter
        // for the configuration in all Logback versions, so we obtain it via
        // reflection to keep the test robust across versions.
        ConfigurableSSLSocketFactory configurable = (ConfigurableSSLSocketFactory) socketFactory;
        Method getSslConfigMethod = ConfigurableSSLSocketFactory.class
                .getDeclaredMethod("getSslConfiguration");
        getSslConfigMethod.setAccessible(true);
        SSLConfiguration configFromFactory = (SSLConfiguration) getSslConfigMethod.invoke(configurable);

        assertSame("The SSLConfiguration inside the factory must be the one supplied to the appender",
                sslConfig, configFromFactory);
    }
}
