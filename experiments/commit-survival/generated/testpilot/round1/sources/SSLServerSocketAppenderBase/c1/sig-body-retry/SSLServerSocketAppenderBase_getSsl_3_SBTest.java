package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_SBTest {

    @Test
    public void testGetSsl() {
        // Minimal concrete subclass of the abstract SSLServerSocketAppenderBase
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppenderBase<Object>() {
            @Override
            public String getRemoteHost() {
                return "localhost";
            }

            @Override
            public int getRemotePort() {
                return 0;
            }

            // Abstract method required by AbstractServerSocketAppender
            @Override
            public ProtocolServerTransport getPST() {
                // For the purpose of this test we can safely return null
                return null;
            }
        };

        // First call should lazily create a non‑null SSLConfiguration instance
        SSLConfiguration first = appender.getSsl();
        assertNotNull("First call to getSsl() should not return null", first);

        // Subsequent calls should return the same instance (no re‑creation)
        SSLConfiguration second = appender.getSsl();
        assertSame("Subsequent call to getSsl() should return the same instance", first, second);
    }
}
