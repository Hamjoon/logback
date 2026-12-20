package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code getServerSocketFactory()} method of
 * {@link SSLServerSocketAppenderBase}.
 */
public class SSLServerSocketAppenderBase_getServerSocketFactory_1_STest {

    /**
     * Concrete subclass that exposes the protected method for testing.
     * Extends the concrete {@link SSLServerSocketAppender} to avoid having to
     * implement the abstract members of {@link SSLServerSocketAppenderBase}.
     */
    private static class TestAppender extends SSLServerSocketAppender<Object> {

        // Prevent the real appender from trying to open sockets during the test.
        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        ServerSocketFactory exposeGetServerSocketFactory() {
            return getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When no SSL configuration is supplied the default factory must be returned.
        ServerSocketFactory defaultFactory = appender.exposeGetServerSocketFactory();
        assertSame("Expected the default ServerSocketFactory when SSL is not configured",
                ServerSocketFactory.getDefault(), defaultFactory);

        // 2. After configuring SSL, a ConfigurableSSLServerSocketFactory must be returned.
        SSLConfiguration sslConfig = new SSLConfiguration(); // minimal config – no keystore needed for the test
        appender.setSsl(sslConfig);

        ServerSocketFactory sslFactory = appender.exposeGetServerSocketFactory();
        assertThat("Expected a ConfigurableSSLServerSocketFactory when SSL is configured",
                sslFactory, Matchers.instanceOf(ConfigurableSSLServerSocketFactory.class));

        // 3. Verify that the factory holds the same SSLConfiguration instance we supplied.
        ConfigurableSSLServerSocketFactory configurableFactory =
                (ConfigurableSSLServerSocketFactory) sslFactory;

        // Try to obtain the configuration via a public getter if it exists.
        SSLConfiguration innerConfig = null;
        try {
            Method getter = ConfigurableSSLServerSocketFactory.class
                    .getMethod("getSslConfiguration");
            innerConfig = (SSLConfiguration) getter.invoke(configurableFactory);
        } catch (NoSuchMethodException ignored) {
            // Fallback to direct field access.
            Field field = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("ssl");
            field.setAccessible(true);
            innerConfig = (SSLConfiguration) field.get(configurableFactory);
        }

        assertSame("The SSLConfiguration inside the factory must be the one we set",
                sslConfig, innerConfig);
    }
}
