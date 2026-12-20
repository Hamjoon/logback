package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_SBTest {

    @Test
    public void testSetSsl() throws Exception {
        // Create a mock of the abstract appender that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractSSLSocketAppender<Object> appender =
                (AbstractSSLSocketAppender<Object>) Mockito.mock(AbstractSSLSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Mock a SSLConfiguration instance.
        SSLConfiguration cfg = Mockito.mock(SSLConfiguration.class);

        // --------------------------------------------------------------------
        // 1) Verify that a non‑null configuration is stored correctly.
        // --------------------------------------------------------------------
        appender.setSsl(cfg);

        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object stored = sslField.get(appender);
        assertSame("The ssl field should contain the configuration passed to setSsl()", cfg, stored);

        // --------------------------------------------------------------------
        // 2) Verify that passing null clears the field.
        // --------------------------------------------------------------------
        appender.setSsl(null);
        Object cleared = sslField.get(appender);
        assertNull("The ssl field should be null after setSsl(null)", cleared);
    }
}
