package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_STest {

    @Test
    public void testGetSsl() {
        // Create a concrete instance of the abstract SSLServerSocketAppenderBase
        SSLServerSocketAppenderBase appender = new SSLServerSocketAppenderBase() {
            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }
        };

        // 1. Verify that the default SSLConfiguration is non‑null
        SSLConfiguration defaultSsl = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", defaultSsl);

        // 2. Replace the SSLConfiguration via the public setter (if present)
        SSLConfiguration customSsl = new SSLConfiguration();
        // The concrete class provides a public setter; if it does not exist,
        // reflection could be used, but the Logback API defines setSsl().
        appender.setSsl(customSsl);

        // 3. Ensure that getSsl() now returns the exact instance we set
        assertSame("getSsl() should return the SSLConfiguration that was set",
                customSsl, appender.getSsl());
    }
}
