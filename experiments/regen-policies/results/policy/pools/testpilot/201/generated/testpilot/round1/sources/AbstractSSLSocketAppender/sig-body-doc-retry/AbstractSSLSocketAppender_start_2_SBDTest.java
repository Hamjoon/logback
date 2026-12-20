package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PostProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that allows injection of a mocked {@link SSLComponent} and provides a
     * reflective accessor for the private {@code socketFactory} field.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        private final SSLComponent sslComponent;

        TestAppender(SSLComponent sslComponent) {
            this.sslComponent = sslComponent;
        }

        /** Required abstract method from {@link AbstractSocketAppender}. */
        @Override
        protected PostProcessor<Object> getPST() {
            // No post‑processing is needed for this test.
            return null;
        }

        /** Provide the SSL component that the appender should use. */
        @Override
        public SSLComponent getSsl() {
            return sslComponent;
        }

        /** Expose the private {@code socketFactory} field via reflection. */
        ConfigurableSSLSocketFactory getCreatedSocketFactory() {
            try {
                java.lang.reflect.Field f = AbstractSSLSocketAppender.class
                        .getDeclaredField("socketFactory");
                f.setAccessible(true);
                return (ConfigurableSSLSocketFactory) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Fail the test immediately if the appender reports an error. */
        @Override
        public void addError(String msg, Throwable ex) {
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
        Mockito.when(mockSslComponent.getSslContext()).thenReturn(mockSslContext);
        Mockito.when(mockSslComponent.getParameters()).thenReturn(mockParameters);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockUnderlyingFactory);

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
        assertTrue("socketFactory should be an instance of ConfigurableSSLSocketFactory",
                createdFactory instanceof ConfigurableSSLSocketFactory);

        // 3. The SSLParametersConfiguration must have received the appender's context.
        Mockito.verify(mockParameters).setContext(appender.getContext());

        // 4. No error should have been reported – the overridden addError would have
        //    thrown an exception if it had been called.
    }
}
