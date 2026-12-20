package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link AbstractSSLSocketAppender#start()}.
 */
public class AbstractSSLSocketAppender_start_2_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that overrides the required abstract methods and avoids real network activity.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        /** expose the protected SSL setters for the test */
        public void setSslConfigurationPublic(SSLConfiguration cfg) {
            super.setSslConfiguration(cfg);
        }

        public void setSslParametersConfigurationPublic(SSLParametersConfiguration cfg) {
            super.setSslParametersConfiguration(cfg);
        }

        @Override
        protected Socket createSocket(String host, int port) throws IOException {
            // Return a dummy socket whose output stream is a harmless ByteArrayOutputStream.
            return new Socket() {
                @Override
                public OutputStream getOutputStream() {
                    return new ByteArrayOutputStream();
                }
            };
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        /**
         * AbstractSocketAppender requires a concrete PatternLayoutBase implementation.
         */
        @Override
        protected PatternLayoutBase<Object> getPST() {
            return new PatternLayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    // Simple, empty layout – sufficient for the start() test.
                    return "";
                }
            };
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange: create the appender and configure it.
        TestAppender appender = new TestAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);

        // Provide a (bare) SSL configuration – the defaults are sufficient for this test.
        SSLConfiguration sslConfig = new SSLConfiguration();
        SSLParametersConfiguration sslParams = new SSLParametersConfiguration();

        // Use the public wrapper methods to set the SSL configuration.
        appender.setSslConfigurationPublic(sslConfig);
        appender.setSslParametersConfigurationPublic(sslParams);

        // Act: invoke the method under test.
        appender.start();

        // Assert: the appender should be started.
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // Assert: a ConfigurableSSLSocketFactory must have been created.
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactory = socketFactoryField.get(appender);
        assertNotNull("socketFactory must not be null after start()", socketFactory);
        assertTrue("socketFactory must be an instance of ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);
    }
}
