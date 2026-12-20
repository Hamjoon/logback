package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that satisfies the abstract contract.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – the test only cares about the start() logic.
        }

        /**
         * {@link AbstractSocketAppender} requires a concrete implementation of
         * {@code getPST()}.  For the purpose of this test the socket factory is
         * created by {@link AbstractSSLSocketAppender#start()}, therefore we can
         * safely return {@code null} here.
         */
        @Override
        protected ProtocolSocketFactory getPST() {
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create the appender and give it a (default) SSL config
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setName("TEST");

        SSLConfiguration sslConfig = new SSLConfiguration(); // default config is sufficient

        // The current Logback version used in the kata does not expose a public
        // setter for the SSL configuration, so we set the private field via
        // reflection.
        Field sslConfigField = AbstractSSLSocketAppender.class.getDeclaredField("sslConfiguration");
        sslConfigField.setAccessible(true);
        sslConfigField.set(appender, sslConfig);

        // ------------------------------------------------------------
        // Act – start the appender
        // ------------------------------------------------------------
        appender.start();

        // ------------------------------------------------------------
        // Assert – the appender should be marked as started
        // ------------------------------------------------------------
        assertTrue("Appender should be started after start()", appender.isStarted());

        // ------------------------------------------------------------
        // Assert – a ConfigurableSSLSocketFactory must have been created
        // ------------------------------------------------------------
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactory = socketFactoryField.get(appender);

        assertNotNull("socketFactory must be non‑null after successful start()", socketFactory);
        assertTrue("socketFactory must be an instance of ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);
    }
}
