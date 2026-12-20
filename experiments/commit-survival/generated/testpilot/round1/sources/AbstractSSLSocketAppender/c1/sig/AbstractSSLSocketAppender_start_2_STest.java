package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * so that we can instantiate it and invoke {@code start()}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the start() behaviour.
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange – create the appender and give it a (default) SSL configuration.
        TestAppender appender = new TestAppender();
        appender.setName("TEST");
        SSLConfiguration sslConfig = new SSLConfiguration(); // default config is sufficient for the test
        appender.setSslConfiguration(sslConfig);

        // Act – start the appender.
        appender.start();

        // Assert – the appender should be marked as started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Assert – a ConfigurableSSLSocketFactory must have been created.
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactory = socketFactoryField.get(appender);
        assertNotNull("socketFactory must be non‑null after successful start()", socketFactory);
        assertTrue("socketFactory must be an instance of ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);
    }
}
