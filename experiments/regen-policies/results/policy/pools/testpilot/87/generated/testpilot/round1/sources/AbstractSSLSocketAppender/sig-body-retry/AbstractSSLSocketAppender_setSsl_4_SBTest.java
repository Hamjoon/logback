package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.PostProcessor;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_setSsl_4_SBTest {

    /**
     * Verifies that {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)} stores the
     * supplied configuration in the internal {@code ssl} field and that passing {@code null}
     * clears the field.
     */
    @Test
    public void testSetSsl() throws Exception {
        // Create a minimal concrete subclass of the abstract appender.
        class DummyAppender extends AbstractSSLSocketAppender<Object> {
            @Override public String getRemoteHost() { return "localhost"; }
            @Override public int getPort() { return 0; }
            @Override public void start() {}
            @Override public void stop() {}

            // AbstractSSLSocketAppender (via AbstractSocketAppender) also requires a
            // PostProcessor accessor.  For the purpose of this test a null implementation
            // is sufficient.
            @Override public PostProcessor<Object> getPST() { return null; }
        }

        DummyAppender appender = new DummyAppender();

        // Prepare a configuration instance.
        SSLConfiguration cfg = new SSLConfiguration();

        // Invoke the method under test.
        appender.setSsl(cfg);

        // Use reflection to read the private 'ssl' field.
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object stored = sslField.get(appender);

        // The stored value must be the same instance we passed.
        assertSame("The ssl field should contain the configuration that was set", cfg, stored);

        // Setting a null configuration must clear the field.
        appender.setSsl(null);
        assertNull("The ssl field should be null after setting null", sslField.get(appender));
    }
}
