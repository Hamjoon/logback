package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSsl()}.
 */
public class AbstractSSLSocketAppender_getSsl_3_SBDTest {

    @Test
    public void testGetSsl() {
        // Create a mock that calls real methods for non‑stubbed invocations.
        AbstractSSLSocketAppender appender = Mockito.mock(
                AbstractSSLSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // First call – ssl field is null, so a new default SSLConfiguration must be created.
        SSLConfiguration first = appender.getSsl();
        assertNotNull("First call to getSsl() should not return null", first);
        assertThat("Returned object should be an SSLConfiguration", first,
                Matchers.instanceOf(SSLConfiguration.class));

        // Second call – the same instance should be returned (no new object created).
        SSLConfiguration second = appender.getSsl();
        assertSame("Subsequent calls to getSsl() must return the same instance", first, second);
    }
}
