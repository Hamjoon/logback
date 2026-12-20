package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_STest {

    @Test
    public void testGetSsl() {
        // Use the concrete implementation of SSLServerSocketAppenderBase
        SSLServerSocketAppenderBase appender = new SSLServerSocketAppender();

        // 1. Verify that the default SSLConfiguration is non‑null
        SSLConfiguration defaultSsl = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", defaultSsl);

        // 2. Replace the SSLConfiguration via the public setter
        SSLConfiguration customSsl = new SSLConfiguration();
        appender.setSsl(customSsl);

        // 3. Ensure that getSsl() now returns the exact instance we set
        assertSame("getSsl() should return the SSLConfiguration that was set",
                customSsl, appender.getSsl());
    }
}
