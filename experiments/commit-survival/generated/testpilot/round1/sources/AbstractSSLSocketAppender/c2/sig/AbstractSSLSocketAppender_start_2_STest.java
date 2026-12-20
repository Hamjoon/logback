package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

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
        // of the abstract append method). No real logging is performed.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setSslConfiguration(sslConfig);
        appender.setSslParametersConfiguration(paramsConfig);

        // -----------------------------------------------------------------
        // Act – start the appender
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Assert – the SSL configuration objects must have been asked to
        // configure the same ConfigurableSSLSocketFactory instance.
        // -----------------------------------------------------------------
        ArgumentCaptor<ConfigurableSSLSocketFactory> captor = ArgumentCaptor.forClass(ConfigurableSSLSocketFactory.class);
        Mockito.verify(sslConfig, Mockito.times(1)).configure(captor.capture());
        ConfigurableSSLSocketFactory createdFactory = captor.getValue();

        // the parameters configuration must receive the *same* factory
        Mockito.verify(paramsConfig, Mockito.times(1)).configure(createdFactory);

        // the appender must be marked as started
        assertTrue("Appender should be started", appender.isStarted());

        // the internal socketFactory field must hold the factory we captured
        java.lang.reflect.Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object fieldValue = sfField.get(appender);
        assertSame("Internal socketFactory should be the one configured", createdFactory, fieldValue);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing. The {@code append} method is a no‑op because the
     * test focuses solely on the {@code start()} lifecycle method.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – we are not testing actual logging behaviour
        }
    }
}
