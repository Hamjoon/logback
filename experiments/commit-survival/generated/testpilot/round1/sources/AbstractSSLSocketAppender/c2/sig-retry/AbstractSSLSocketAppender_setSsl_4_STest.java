package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_setSsl_4_STest {

    @Test
    public void testSetSsl() throws Exception {
        // Create a minimal concrete instance of the abstract class
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            // AbstractSocketAppender declares this abstract method; a simple stub is enough for the test.
            @Override
            protected PatternLayoutEncoder getPST() {
                return null;
            }
        };

        // ---------- non‑null SSLConfiguration ----------
        SSLConfiguration cfg = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(cfg);

        // The socket factory must be created and be of the expected type
        assertNotNull("SocketFactory should not be null after setting a non‑null SSLConfiguration",
                appender.getSocketFactory());
        assertTrue("SocketFactory should be a ConfigurableSSLSocketFactory",
                appender.getSocketFactory() instanceof ConfigurableSSLSocketFactory);

        ConfigurableSSLSocketFactory csf = (ConfigurableSSLSocketFactory) appender.getSocketFactory();

        // Verify that the ConfigurableSSLSocketFactory holds the same SSLConfiguration instance.
        // Prefer a public getter if it exists; otherwise fall back to reflection.
        SSLConfiguration innerCfg;
        try {
            // try public getter (logback 1.5+)
            innerCfg = (SSLConfiguration) ConfigurableSSLSocketFactory.class
                    .getMethod("getSsl")
                    .invoke(csf);
        } catch (NoSuchMethodException ex) {
            // fallback to direct field access
            java.lang.reflect.Field f = ConfigurableSSLSocketFactory.class.getDeclaredField("ssl");
            f.setAccessible(true);
            innerCfg = (SSLConfiguration) f.get(csf);
        }
        assertSame("The SSLConfiguration stored in the socket factory must be the one supplied",
                cfg, innerCfg);

        // ---------- null SSLConfiguration ----------
        appender.setSsl(null);
        assertNull("SocketFactory should be cleared when a null SSLConfiguration is supplied",
                appender.getSocketFactory());
    }
}
