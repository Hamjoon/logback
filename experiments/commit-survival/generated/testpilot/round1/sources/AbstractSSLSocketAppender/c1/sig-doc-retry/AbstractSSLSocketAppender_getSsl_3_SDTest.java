package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractSSLSocketAppender_getSsl_3_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for the test.  The only abstract method that must be supplied
     * by {@code AbstractSocketAppender} (the superclass of
     * {@code AbstractSSLSocketAppender}) is {@code getPST()}, which we simply
     * return {@code null} because the test does not depend on its behaviour.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – the test only needs an instantiable appender
        }

        @Override
        protected PatternLayout getPST() {
            // The concrete implementation is irrelevant for this test.
            return null;
        }
    }

    /**
     * Verifies that {@link AbstractSSLSocketAppender#getSsl()} returns a default
     * {@link SSLConfiguration} when none has been set and that it returns the
     * exact instance that was supplied via {@code setSsl(...)}.
     */
    @Test
    public void testGetSsl() {
        // Create a minimal concrete subclass of the abstract appender.
        AbstractSSLSocketAppender<Object> appender = new TestAppender();

        // 1️⃣  When no SSL configuration has been supplied, getSsl() must return
        // a non‑null default configuration.
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);
        // The default instance should be a fresh object (i.e. not the same as a
        // newly created one) – we only check that it is an instance of the
        // expected type.
        assertThat(defaultConfig, instanceOf(SSLConfiguration.class));

        // 2️⃣  After explicitly setting a configuration, getSsl() must return
        // that exact instance.
        SSLConfiguration customConfig = new SSLConfiguration();
        appender.setSsl(customConfig);

        SSLConfiguration returnedConfig = appender.getSsl();
        assertSame("Returned SSL configuration should be the same instance that was set",
                customConfig, returnedConfig);
    }
}
