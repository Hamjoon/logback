package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLServerSocketAppenderBase#getServerSocketFactory()}.
 */
public class SSLServerSocketAppenderBase_getServerSocketFactory_1_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * that satisfies the abstract contract required for the test.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {

        /** No‑op server start – not needed for this unit test. */
        @Override
        protected void startServer() {
            // intentionally empty
        }

        /** No‑op server stop – not needed for this unit test. */
        @Override
        protected void stopServer() {
            // intentionally empty
        }

        /**
         * The abstract {@code getPST()} method (present in the Logback
         * version used for the kata) must be implemented.  Its exact
         * semantics are irrelevant for this test, so we simply return
         * a dummy value.
         */
        @Override
        public int getPST() {
            return 0;
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // 1. Create a concrete instance of the abstract base class.
        SSLServerSocketAppenderBase appender = new TestAppender();

        // 2. When no SSL configuration is supplied the factory must be null.
        assertNull("Factory should be null when SSL configuration is not set",
                appender.getServerSocketFactory());

        // 3. Supply an SSLConfiguration via reflection (the setter is not
        //    present in the version of Logback used for this kata).
        SSLConfiguration sslConfig = new SSLConfiguration(); // default (empty) config is sufficient
        Field cfgField = SSLServerSocketAppenderBase.class.getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        cfgField.set(appender, sslConfig);

        // 4. After the configuration is in place the factory must be created.
        Object factory = appender.getServerSocketFactory();
        assertNotNull("Factory should not be null after SSL configuration is set", factory);
        assertThat("Factory should be an instance of ConfigurableSSLServerSocketFactory",
                factory, Matchers.instanceOf(ConfigurableSSLServerSocketFactory.class));

        ConfigurableSSLServerSocketFactory csf = (ConfigurableSSLServerSocketFactory) factory;

        // 5. Verify that the factory holds the exact SSLConfiguration we supplied.
        Field innerCfgField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("sslConfiguration");
        innerCfgField.setAccessible(true);
        SSLConfiguration innerConfig = (SSLConfiguration) innerCfgField.get(csf);
        assertSame("The factory must contain the SSLConfiguration that was set on the appender",
                sslConfig, innerConfig);
    }
}
