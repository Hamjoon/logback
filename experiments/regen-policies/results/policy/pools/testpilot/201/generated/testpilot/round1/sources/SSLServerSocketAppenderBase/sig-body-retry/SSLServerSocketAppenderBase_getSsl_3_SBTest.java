package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_SBTest {

    @Test
    public void testGetSsl() {
        // Create a minimal concrete subclass of the abstract SSLServerSocketAppenderBase
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the concrete class to invoke getSsl()
            }

            @Override
            protected ProtocolServerThread getPST() {
                // Not required for this test; returning null is sufficient
                return null;
            }
        };

        // First invocation should lazily create a non‑null SSLConfiguration instance
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("First call to getSsl() must return a non‑null SSLConfiguration", firstCall);

        // Subsequent invocations must return the same instance (no re‑creation)
        SSLConfiguration secondCall = appender.getSsl();
        assertSame(
                "Subsequent call to getSsl() must return the same SSLConfiguration instance",
                firstCall,
                secondCall
        );
    }
}
