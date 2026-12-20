package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_STest {

    @Test
    public void testGetSsl() {
        // Create a minimal concrete subclass of the abstract SSLServerSocketAppenderBase
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppenderBase<Object>() {
            @Override
            protected void startServer() {
                // no‑op for test
            }

            @Override
            protected void stopServer() {
                // no‑op for test
            }

            @Override
            protected void acceptConnections() {
                // no‑op for test
            }
        };

        // 1. Verify that the default SSL configuration is non‑null
        SSLConfiguration defaultSsl = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultSsl);

        // 2. Create a custom SSLConfiguration and set it on the appender
        SSLConfiguration customSsl = new SSLConfiguration();
        customSsl.setKeyStore("myKeystore");
        customSsl.setKeyStorePassword("secret");
        appender.setSsl(customSsl);

        // 3. Verify that getSsl now returns the custom instance
        SSLConfiguration retrievedSsl = appender.getSsl();
        assertSame("getSsl should return the SSLConfiguration that was set via setSsl", customSsl, retrievedSsl);
    }
}
