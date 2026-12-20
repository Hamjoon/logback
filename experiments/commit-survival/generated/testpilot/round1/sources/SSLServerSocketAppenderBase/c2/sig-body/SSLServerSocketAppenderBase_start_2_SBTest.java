package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.ServerSocketFactory;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_SBTest {

    /**
     * Concrete subclass that exposes the protected members we need to verify.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {
        private final SSLComponent sslComponent;
        private boolean errorCalled = false;
        private String errorMessage = null;
        private Throwable errorThrowable = null;

        TestAppender(SSLComponent sslComponent) {
            this.sslComponent = sslComponent;
        }

        @Override
        protected SSLComponent getSsl() {
            return sslComponent;
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            errorCalled = true;
            errorMessage = msg;
            errorThrowable = ex;
        }

        boolean isErrorCalled() {
            return errorCalled;
        }

        ConfigurableSSLServerSocketFactory getSocketFactory() {
            // socketFactory is a protected field in the superclass hierarchy
            return (ConfigurableSSLServerSocketFactory) this.socketFactory;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the SSLComponent and its collaborators
        SSLComponent mockSsl = Mockito.mock(SSLComponent.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        ServerSocketFactory mockServerSocketFactory = Mockito.mock(ServerSocketFactory.class);

        // Define the behaviour of the mocks
        Mockito.when(mockSsl.createContext(Mockito.any())).thenReturn(mockSslContext);
        Mockito.when(mockSsl.getParameters()).thenReturn(mockParams);
        Mockito.when(mockSslContext.getServerSocketFactory()).thenReturn(mockServerSocketFactory);
        // setContext is a void method – we just let it do nothing
        Mockito.doNothing().when(mockParams).setContext(Mockito.any());

        // Create the concrete appender that uses the mocked SSLComponent
        TestAppender appender = new TestAppender(mockSsl);

        // ----- Act -----------------------------------------------------------
        appender.start();

        // ----- Assert --------------------------------------------------------
        // No error should have been reported
        assertFalse("addError should not have been called", appender.isErrorCalled());

        // The socketFactory field must have been initialised
        ConfigurableSSLServerSocketFactory factory = appender.getSocketFactory();
        assertNotNull("socketFactory should have been created", factory);

        // The factory should have been constructed with the mocked parameters
        // (We cannot directly inspect the internal fields without reflection,
        //  but we can at least verify that the factory is of the expected type.)
        assertEquals("Factory should be of type ConfigurableSSLServerSocketFactory",
                ConfigurableSSLServerSocketFactory.class, factory.getClass());
    }
}
