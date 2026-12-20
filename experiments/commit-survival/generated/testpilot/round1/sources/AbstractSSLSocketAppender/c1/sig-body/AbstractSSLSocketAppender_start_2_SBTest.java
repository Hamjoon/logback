package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

/**
 * Tests the {@code start()} method of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppender_start_2_SBTest {

    @Test
    public void testStart() throws Exception {
        // Mock collaborators
        SSLComponent mockSsl = Mockito.mock(SSLComponent.class);
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);

        // Stub the SSLComponent behaviour
        Mockito.when(mockSsl.createContext(Mockito.any())).thenReturn(mockSslContext);
        Mockito.when(mockSsl.getParameters()).thenReturn(mockParams);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockFactory);

        // Create a concrete appender that uses the mocked SSLComponent
        TestAppender appender = new TestAppender(mockSsl);

        // Invoke the method under test
        appender.start();

        // Verify that the appender is started (super.start() was called)
        assertTrue("Appender should be started", appender.isStarted());

        // Verify that the SSLParametersConfiguration received the context
        Mockito.verify(mockParams).setContext(appender.getContext());

        // Verify that a ConfigurableSSLSocketFactory was created and stored
        ConfigurableSSLSocketFactory createdFactory = appender.getSocketFactory();
        assertNotNull("socketFactory should be set", createdFactory);
        assertSame("Underlying SSLSocketFactory should be the mock",
                mockFactory, createdFactory.getSocketFactory());
    }

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * exposing the protected {@code socketFactory} field for assertions.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        private final SSLComponent sslComponent;

        TestAppender(SSLComponent sslComponent) {
            this.sslComponent = sslComponent;
        }

        @Override
        protected SSLComponent getSsl() {
            return sslComponent;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        ConfigurableSSLSocketFactory getSocketFactory() {
            return this.socketFactory;
        }
    }
}
