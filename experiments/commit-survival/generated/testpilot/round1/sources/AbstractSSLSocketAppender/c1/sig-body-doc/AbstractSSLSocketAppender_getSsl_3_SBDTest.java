package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_SBDTest {

    @Test
    public void testGetSsl() {
        // Create a minimal concrete subclass of the abstract appender.
        AbstractSSLSocketAppender<String> appender = new AbstractSSLSocketAppender<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing.
            }
        };

        // First invocation should create a default SSLConfiguration instance.
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("The first call to getSsl() must not return null", firstCall);

        // Subsequent invocations must return the same instance (no new objects).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls to getSsl() must return the same instance",
                firstCall, secondCall);

        // Mutate the configuration and verify the mutation is retained,
        // confirming that the same object is being reused.
        firstCall.setKeyStore("testKeystore");
        SSLConfiguration thirdCall = appender.getSsl();
        assertSame("The SSLConfiguration instance should remain the same after mutation",
                firstCall, thirdCall);
        assertEquals("The mutated property must be retained",
                "testKeystore", thirdCall.getKeyStore());
    }
}
