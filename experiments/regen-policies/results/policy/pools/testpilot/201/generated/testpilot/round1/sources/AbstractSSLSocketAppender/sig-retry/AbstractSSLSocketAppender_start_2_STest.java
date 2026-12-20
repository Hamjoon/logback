package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@code start()} method of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppender_start_2_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that supplies the abstract methods with dummy values.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            // dummy port – the socket is never actually opened in this test
            return 0;
        }

        @Override
        public OutputStream getOutputStream() {
            // The appender never writes to the stream in this test,
            // so an in‑memory stream is sufficient.
            return new ByteArrayOutputStream();
        }

        @Override
        public PrintStream getPST() {
            // Required by AbstractSocketAppender – a dummy PrintStream is enough.
            return new PrintStream(new ByteArrayOutputStream());
        }
    }

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a (mostly default) SSL configuration.
        // ------------------------------------------------------------
        SSLConfiguration sslConfig = new SSLConfiguration();

        // ------------------------------------------------------------
        // 2. Create the concrete appender and inject the configuration.
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // The setter for the SSL configuration is not public in the version
        // of Logback used for this test, so we set the private field via reflection.
        Field sslConfigField = AbstractSSLSocketAppender.class.getDeclaredField("sslConfiguration");
        sslConfigField.setAccessible(true);
        sslConfigField.set(appender, sslConfig);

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
