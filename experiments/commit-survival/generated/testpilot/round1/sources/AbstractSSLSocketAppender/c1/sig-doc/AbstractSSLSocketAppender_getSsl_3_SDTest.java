package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractSSLSocketAppender_getSsl_3_SDTest {

    /**
     * Verifies that {@link AbstractSSLSocketAppender#getSsl()} returns a default
     * {@link SSLConfiguration} when none has been set and that it returns the
     * exact instance that was supplied via {@code setSsl(...)}.
     */
    @Test
    public void testGetSsl() {
        // Create a minimal concrete subclass of the abstract appender.
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the class to be instantiable for the test
            }
        };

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
