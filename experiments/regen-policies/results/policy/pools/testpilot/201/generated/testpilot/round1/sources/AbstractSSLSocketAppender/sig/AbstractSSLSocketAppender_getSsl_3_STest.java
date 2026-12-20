package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_STest {

    // Minimal concrete implementation of the abstract class so we can instantiate it.
    private static class DummyAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testGetSsl() {
        DummyAppender appender = new DummyAppender();

        // First call should return a non‑null SSLConfiguration instance.
        SSLConfiguration ssl1 = appender.getSsl();
        assertNotNull("getSsl() should not return null", ssl1);

        // Subsequent calls must return the same instance (no re‑creation).
        SSLConfiguration ssl2 = appender.getSsl();
        assertSame("getSsl() should return the same instance on repeated calls", ssl1, ssl2);

        // Changing a property on the returned configuration should be reflected
        // on the same instance obtained later.
        String testKeyStore = "testKeystore.jks";
        ssl1.setKeyStore(testKeyStore);
        assertEquals("The keyStore property should be set correctly",
                testKeyStore, ssl2.getKeyStore());
    }
}
