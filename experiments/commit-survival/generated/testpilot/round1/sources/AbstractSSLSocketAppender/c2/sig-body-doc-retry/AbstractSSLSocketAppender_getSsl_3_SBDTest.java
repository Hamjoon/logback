package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSsl()}.
 */
public class AbstractSSLSocketAppender_getSsl_3_SBDTest {

    @Test
    public void testGetSsl() {
        // Create a minimal concrete subclass of the abstract appender.
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the getSsl() behavior.
            }

            // AbstractSocketAppender requires this method; a simple stub is sufficient for the test.
            @Override
            protected PatternLayoutEncoder<Object> getPST() {
                return null;
            }
        };

        // 1. When no SSL configuration has been set, getSsl() should create a default one.
        SSLConfiguration firstSsl = appender.getSsl();
        assertNotNull("The default SSLConfiguration should not be null", firstSsl);
        assertThat("The returned object should be an SSLConfiguration",
                firstSsl, Matchers.instanceOf(SSLConfiguration.class));

        // 2. Subsequent calls should return the same instance (no new objects created).
        SSLConfiguration secondSsl = appender.getSsl();
        assertSame("Repeated calls must return the same SSLConfiguration instance",
                firstSsl, secondSsl);

        // 3. If a custom SSLConfiguration is supplied via the setter, getSsl() must return it.
        SSLConfiguration customSsl = new SSLConfiguration();
        appender.setSsl(customSsl);
        SSLConfiguration afterSetSsl = appender.getSsl();
        assertSame("After setting a custom SSLConfiguration, getSsl() should return that instance",
                customSsl, afterSetSsl);
    }
}
