package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import javax.net.SocketFactory;
import java.lang.reflect.Method;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSocketFactory_1_SBDTest {

    /**
     * Concrete subclass that supplies the minimal abstract contract of
     * {@link AbstractSSLSocketAppender}.  The generic type parameter is {@code Object}
     * because the tests do not depend on any specific logging event type.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0; // dummy port – we never actually open a socket in this test
        }

        @Override
        protected InetAddress getRemoteAddress() {
            return null; // not used for this test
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

        ConfigurableSSLSocketFactory configurable = (ConfigurableSSLSocketFactory) socketFactory;
        // The ConfigurableSSLSocketFactory should hold the same SSLConfiguration we set
        assertSame("The SSLConfiguration inside the factory must be the one supplied to the appender",
                sslConfig, configurable.getSslConfiguration());
    }
}
