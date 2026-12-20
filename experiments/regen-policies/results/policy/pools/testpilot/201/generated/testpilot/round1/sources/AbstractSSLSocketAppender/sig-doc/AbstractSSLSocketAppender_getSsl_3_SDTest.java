package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSsl()}.
 */
public class AbstractSSLSocketAppender_getSsl_3_SDTest {

    /**
     * Verifies that {@code getSsl()} returns a non‑null default configuration
     * when none has been set, and that it returns a previously supplied
     * configuration after it is injected (via reflection, because the setter is
     * protected in the real class).
     */
    @Test
    public void testGetSsl() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a minimal concrete subclass of the abstract appender.
        // --------------------------------------------------------------------
        class TestAppender extends AbstractSSLSocketAppender<Object> {
            @Override
            protected void append(Object eventObject) {
                // no‑op – not needed for this test
            }
        }

        TestAppender appender = new TestAppender();

        // --------------------------------------------------------------------
        // 2. When no SSL configuration has been supplied, getSsl() must return
        //    a default (non‑null) SSLConfiguration instance.
        // --------------------------------------------------------------------
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);
        assertTrue("Returned object must be an SSLConfiguration",
                defaultConfig instanceof SSLConfiguration);

        // --------------------------------------------------------------------
        // 3. Inject a custom SSLConfiguration instance via reflection.
        // --------------------------------------------------------------------
        SSLConfiguration customConfig = new SSLConfiguration();
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        sslField.set(appender, customConfig);

        // --------------------------------------------------------------------
        // 4. Now getSsl() must return the exact instance we injected.
        // --------------------------------------------------------------------
        SSLConfiguration returnedConfig = appender.getSsl();
        assertSame("getSsl() should return the custom configuration that was set",
                customConfig, returnedConfig);

        // --------------------------------------------------------------------
        // 5. The default configuration obtained earlier must be a different
        //    instance from the custom one.
        // --------------------------------------------------------------------
        assertNotSame("Default configuration should differ from the custom one",
                defaultConfig, customConfig);
    }
}
