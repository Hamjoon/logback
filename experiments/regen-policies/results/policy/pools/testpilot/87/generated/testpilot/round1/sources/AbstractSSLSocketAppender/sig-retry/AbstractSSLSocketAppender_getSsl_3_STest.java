package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSsl()}.
 */
public class AbstractSSLSocketAppender_getSsl_3_STest {

    /**
     * Verifies that {@code getSsl()} returns {@code null} before a configuration is set
     * and returns the exact instance that was supplied via {@code setSsl(...)} afterwards.
     */
    @Test
    public void testGetSsl() {
        // Create a mock of the abstract class that delegates to real methods.
        @SuppressWarnings("unchecked")
        AbstractSSLSocketAppender<Object> appender =
                (AbstractSSLSocketAppender<Object>) Mockito.mock(
                        AbstractSSLSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Initially no SSL configuration should be present.
        assertNull("SSL configuration should be null before being set", appender.getSsl());

        // Prepare a mock SSLConfiguration and assign it.
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockSsl);

        // The getter must return the exact instance that was set.
        SSLConfiguration returned = appender.getSsl();
        assertSame("getSsl() should return the SSLConfiguration that was set", mockSsl, returned);
        assertTrue("Returned object should be an instance of SSLConfiguration",
                returned instanceof SSLConfiguration);
    }
}
