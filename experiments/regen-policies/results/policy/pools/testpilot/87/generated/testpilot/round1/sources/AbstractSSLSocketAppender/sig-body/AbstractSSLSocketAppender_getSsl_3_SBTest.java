package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_SBTest {

    /**
     * Concrete subclass of the abstract appender so we can instantiate it.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testGetSsl() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. First call should lazily create a non‑null SSLConfiguration instance.
        SSLConfiguration first = appender.getSsl();
        assertNotNull("First call to getSsl() should not return null", first);
        assertTrue("Returned object should be an instance of SSLConfiguration",
                first instanceof SSLConfiguration);

        // 2. Subsequent calls should return the same instance (no new objects created).
        SSLConfiguration second = appender.getSsl();
        assertSame("Subsequent call to getSsl() should return the same instance",
                first, second);

        // 3. If the private field 'ssl' is pre‑populated, getSsl() must return that exact object.
        SSLConfiguration mockSsl = new SSLConfiguration(); // could also be a mock
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        sslField.set(appender, mockSsl);

        SSLConfiguration third = appender.getSsl();
        assertSame("When the ssl field is manually set, getSsl() must return that object",
                mockSsl, third);
    }
}
