package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_STest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create mocks for the SSL configuration objects
        // -----------------------------------------------------------------
        SSLConfiguration sslConfig = Mockito.mock(SSLConfiguration.class);
        SSLParametersConfiguration paramsConfig = Mockito.mock(SSLParametersConfiguration.class);

        // -----------------------------------------------------------------
        // Create a concrete appender (the abstract class needs an implementation
        // of the abstract append method and the abstract getPST method). No real
        // logging is performed.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);

        // -----------------------------------------------------------------
        // Inject the mocked configuration objects via reflection (the
        // corresponding setters are not part of the public API in this
        // version of Logback).
        // -----------------------------------------------------------------
        Field sslConfigField = AbstractSSLSocketAppender.class.getDeclaredField("sslConfiguration");
        sslConfigField.setAccessible(true);
        sslConfigField.set(appender, sslConfig);

        Field paramsConfigField = AbstractSSLSocketAppender.class.getDeclaredField("sslParametersConfiguration");
        paramsConfigField.setAccessible(true);
        paramsConfigField.set(appender, paramsConfig);

        // -----------------------------------------------------------------
        // Act – start the appender
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Assert – the appender must be marked as started
        // -----------------------------------------------------------------
        assertTrue("Appender should be started", appender.isStarted());

        // -----------------------------------------------------------------
        // The internal socketFactory field must hold a non‑null factory that
        // was created during start().
        // -----------------------------------------------------------------
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object fieldValue = sfField.get(appender);
        assertNotNull("Internal socketFactory should have been created", fieldValue);
        assertTrue("Internal socketFactory should be a ConfigurableSSLSocketFactory",
                fieldValue instanceof ConfigurableSSLSocketFactory);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing. The {@code append} method is a no‑op because the
     * test focuses solely on the {@code start()} lifecycle method.
     *
     * {@link AbstractSSLSocketAppender} inherits an additional abstract method
     * {@code getPST()} from {@link AbstractSocketAppender}.  For the purpose of
     * this test we can safely return {@code null}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – we are not testing actual logging behaviour
        }

        @Override
        protected PatternLayoutBase<Object> getPST() {
            // No pattern layout is required for this test.
            return null;
        }
    }
}
