package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_SBDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that allows us to inject a mocked {@link SSLComponent} and expose the
     * protected {@code socketFactory} field for verification.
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

        ConfigurableSSLSocketFactory getCreatedSocketFactory() {
            return this.socketFactory;
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            // Fail the test immediately if an error is reported.
            throw new RuntimeException(msg, ex);
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the SSL‑related collaborators.
        SSLComponent mockSslComponent = Mockito.mock(SSLComponent.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory mockUnderlyingFactory = Mockito.mock(SSLSocketFactory.class);

        // Define the behaviour of the mocks.
        Mockito.when(mockSslComponent.createContext(Mockito.any()))
               .thenReturn(mockSslContext);
        Mockito.when(mockSslComponent.getParameters())
               .thenReturn(mockParameters);
        Mockito.when(mockSslContext.getSocketFactory())
               .thenReturn(mockUnderlyingFactory);

        // Create the appender under test and give it a real ContextBase.
        TestAppender appender = new TestAppender(mockSslComponent);
        appender.setContext(new ContextBase());

        // ----- Act -----------------------------------------------------------
        appender.start();

        // ----- Assert --------------------------------------------------------
        // 1. The appender must be marked as started (super.start() was invoked).
        assertTrue("Appender should be started", appender.isStarted());

        // 2. The socketFactory field must have been populated with a
        //    ConfigurableSSLSocketFactory that wraps the mocked underlying factory.
        ConfigurableSSLSocketFactory createdFactory = appender.getCreatedSocketFactory();
        assertNotNull("socketFactory should not be null after start()", createdFactory);
        // The underlying factory inside ConfigurableSSLSocketFactory is not directly
        // accessible, but we can at least verify that the instance is of the expected type.
        assertTrue("socketFactory should be an instance of ConfigurableSSLSocketFactory",
                createdFactory instanceof ConfigurableSSLSocketFactory);

        // 3. The SSLParametersConfiguration must have received the appender's context.
        Mockito.verify(mockParameters).setContext(appender.getContext());

        // 4. No error should have been reported – the test would have failed via
        //    the overridden addError method if that happened.
    }
}
