package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_SBTest {

    @Test
    public void testGetSsl() {
        // Create a minimal concrete subclass of the abstract appender.
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the class to be instantiable for the test.
            }
        };

        // First call – ssl field is null, so a new SSLConfiguration must be created.
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("The first call to getSsl() should create a non‑null SSLConfiguration", firstCall);

        // Second call – the same instance should be returned (no new object created).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls to getSsl() must return the same SSLConfiguration instance",
                firstCall, secondCall);
    }
}
