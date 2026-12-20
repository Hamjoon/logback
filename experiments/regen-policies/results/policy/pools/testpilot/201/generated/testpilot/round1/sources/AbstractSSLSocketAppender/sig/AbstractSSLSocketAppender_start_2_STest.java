package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Tests the {@code start()} method of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppender_start_2_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that supplies the abstract methods with dummy values.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0; // dummy port – the socket is never actually opened in this test
        }

        @Override
        protected OutputStream getOutputStream() {
            // The appender never writes to the stream in this test, so a simple
            // in‑memory stream is sufficient.
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a (mostly default) SSL configuration.
        // ------------------------------------------------------------
        SSLConfiguration sslConfig = new SSLConfiguration();
        // The SSLParametersConfiguration is required for the factory creation.
        sslConfig.setSslParametersConfiguration(new SSLParametersConfiguration());

        // ------------------------------------------------------------
        // 2. Create the concrete appender and inject the configuration.
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setSslConfiguration(sslConfig);

        // ------------------------------------------------------------
        // 3. Invoke the method under test.
        // ------------------------------------------------------------
        appender.start();

        // ------------------------------------------------------------
        // 4. Verify that the appender reports itself as started.
        // ------------------------------------------------------------
        assertTrue("Appender should be started after a successful start()", appender.isStarted());

        // ------------------------------------------------------------
        // 5. Verify that a ConfigurableSSLSocketFactory has been created.
        // ------------------------------------------------------------
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactory = socketFactoryField.get(appender);

        assertNotNull("socketFactory must be non‑null after start()", socketFactory);
        assertTrue("socketFactory must be an instance of ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);
    }
}
