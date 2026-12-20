package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.apache.commons.net.ProtocolSocketFactory;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_STest {

    /**
     * Verifies that {@link AbstractSSLSocketAppender#start()} creates a
     * {@link ConfigurableSSLSocketFactory} based on the supplied {@link SSLConfiguration}
     * and that the appender reports itself as started.
     */
    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a mock SSLConfiguration – we only need an instance, its behaviour is not used
        SSLConfiguration mockSsl = new SSLConfiguration();

        // concrete appender that can be instantiated
        TestAppender appender = new TestAppender();
        appender.setSsl(mockSsl);               // supplied SSL configuration
        appender.setName("test");               // required by AppenderBase.start()
        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert ---------------------------------------------------------
        // 1. the appender must be marked as started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // 2. a ConfigurableSSLSocketFactory must have been created
        Field socketFactoryField = AbstractSSLSocketAppender.class
                .getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        ConfigurableSSLSocketFactory socketFactory =
                (ConfigurableSSLSocketFactory) socketFactoryField.get(appender);
        assertNotNull("socketFactory should be non‑null after start()", socketFactory);

        // 3. the socket factory must hold the same SSLConfiguration we supplied
        Field sslConfigField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("sslConfiguration");
        sslConfigField.setAccessible(true);
        SSLConfiguration actualSsl = (SSLConfiguration) sslConfigField.get(socketFactory);
        assertSame("socketFactory must contain the SSLConfiguration set on the appender",
                mockSsl, actualSsl);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing. The abstract methods are stubbed with harmless
     * values – they are never exercised by the {@code start()} test.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public ProtocolSocketFactory getPST() {
            // Not needed for this test – return a dummy value.
            return null;
        }

        @Override
        protected OutputStream getOutputStream() {
            // a dummy stream – the appender never writes to it in this test
            return new ByteArrayOutputStream();
        }
    }
}
