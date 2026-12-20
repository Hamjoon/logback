package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_SBTest {

    @Test
    public void testGetSsl() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractSSLSocketAppender<String> appender = new AbstractSSLSocketAppender<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }

            // AbstractSocketAppender declares this abstract method; we provide a trivial implementation.
            @Override
            protected Protocol getPST() {
                // Returning null is acceptable for this test because the SSL logic does not depend on it.
                return null;
            }
        };

        // First call should lazily create a non‑null SSLConfiguration instance.
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("First call to getSsl() should not return null", firstCall);
        assertTrue("Returned object should be an instance of SSLConfiguration",
                firstCall instanceof SSLConfiguration);

        // Subsequent calls should return the same instance (no new objects created).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent call to getSsl() should return the same instance",
                firstCall, secondCall);
    }
}
