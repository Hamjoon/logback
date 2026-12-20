package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.server.SSLServerSocketAppender;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_STest {

    @Test
    public void testGetSsl() {
        // Use the concrete SSLServerSocketAppender (a concrete subclass of SSLServerSocketAppenderBase)
        SSLServerSocketAppenderBase appender = new SSLServerSocketAppender();

        // 1. Verify that the default SSL configuration is non‑null
        SSLConfiguration defaultSsl = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultSsl);

        // 2. Create a custom SSLConfiguration and set it on the appender
        SSLConfiguration customSsl = new SSLConfiguration();
        // No need to set any fields – we only care that the instance is stored correctly
        appender.setSsl(customSsl);

        // 3. Verify that getSsl now returns the custom instance
        SSLConfiguration retrievedSsl = appender.getSsl();
        assertSame(
                "getSsl should return the SSLConfiguration that was set via setSsl",
                customSsl,
                retrievedSsl
        );
    }
}
