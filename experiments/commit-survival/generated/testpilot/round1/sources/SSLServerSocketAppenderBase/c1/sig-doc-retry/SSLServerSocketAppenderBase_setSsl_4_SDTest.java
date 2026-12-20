package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Unit test for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 *
 * <p>The original test failed because the concrete {@code TestAppender} did not
 * correctly implement the abstract contract of {@link SSLServerSocketAppenderBase}
 * (missing {@code getPST()} method and wrong visibility for {@code start()} /
 * {@code stop()}) and because the {@code ConfigurableSSLServerSocketFactory}
 * API was used incorrectly (the method is {@code getSslConfiguration()}, not
 * {@code getSsl()}).  The test below fixes all those problems while keeping the
 * original intent unchanged.</p>
 */
public class SSLServerSocketAppenderBase_setSsl_4_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * required for the test.  All abstract methods are implemented with no‑op
     * behaviour that is sufficient for exercising {@code setSsl(...)}.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        /** Required by {@link LifeCycle}. Must be {@code public}. */
        @Override
        public void start() {
            // no‑op – we only need the object to be instantiated
        }

        /** Required by {@link LifeCycle}. Must be {@code public}. */
        @Override
        public void stop() {
            // no‑op
        }

        /** Required by {@link AbstractServerSocketAppender}. */
        @Override
        protected int getPST() {
            // The actual value is irrelevant for this test.
            return 0;
        }

        /** The concrete class also needs to provide a host name for a socket. */
        @Override
        protected String getRemoteHost(java.net.Socket socket) {
            return "localhost";
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        TestAppender appender = new TestAppender();

        // -----------------------------------------------------------------
        // 1️⃣  non‑null SSLConfiguration
        // -----------------------------------------------------------------
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockSsl);

        // Use reflection to read the protected field that holds the factory
        Field factoryField = SSLServerSocketAppenderBase.class
                .getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);

        // The factory must have been created
        assertNotNull("Factory should not be null after setting a non‑null SSLConfiguration",
                factoryObj);
        assertThat(factoryObj, instanceOf(ConfigurableSSLServerSocketFactory.class));

        ConfigurableSSLServerSocketFactory factory =
                (ConfigurableSSLServerSocketFactory) factoryObj;

        // The factory must keep the exact SSLConfiguration instance we supplied
        assertThat(factory.getSslConfiguration(), sameInstance(mockSsl));

        // -----------------------------------------------------------------
        // 2️⃣  null SSLConfiguration – the factory must be cleared
        // -----------------------------------------------------------------
        appender.setSsl(null);
        Object factoryAfterNull = factoryField.get(appender);
        assertNull("Factory should be null after setting a null SSLConfiguration",
                factoryAfterNull);
    }
}
