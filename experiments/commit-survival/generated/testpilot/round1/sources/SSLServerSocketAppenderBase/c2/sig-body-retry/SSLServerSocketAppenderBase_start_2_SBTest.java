package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import java.net.ServerSocketFactory;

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

        /* --------------------------------------------------------------------- */
        /*  Overrides required by the superclass hierarchy                        */
        /* --------------------------------------------------------------------- */

        @Override
        public SSLComponent getSsl() {
            return sslComponent;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorCalled = true;
            errorMessage = msg;
            errorThrowable = ex;
        }

        /**
         * {@link AbstractServerSocketAppender} declares this method as abstract.
         * For the purpose of this test a {@code null} implementation is sufficient.
         */
        @Override
        protected Object getPST() {
            return null;
        }

        /* --------------------------------------------------------------------- */
        /*  Helper methods used by the test                                        */
        /* --------------------------------------------------------------------- */

        boolean isErrorCalled() {
            return errorCalled;
        }

        /**
         * The {@code socketFactory} field in {@link SSLServerSocketAppenderBase}
         * is private, therefore we obtain it via reflection.
         */
        ConfigurableSSLServerSocketFactory getSocketFactory() {
            try {
                java.lang.reflect.Field f = SSLServerSocketAppenderBase.class
                        .getDeclaredField("socketFactory");
                f.setAccessible(true);
                return (ConfigurableSSLServerSocketFactory) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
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
        Mockito.when(mockSsl.createContext(Mockito.anyString())).thenReturn(mockSslContext);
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

        // The factory should be of the expected type
        assertEquals("Factory should be of type ConfigurableSSLServerSocketFactory",
                ConfigurableSSLServerSocketFactory.class, factory.getClass());
    }
}
