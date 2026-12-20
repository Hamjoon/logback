package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_SBDTest {

    /**
     * Concrete test implementation of {@link SSLServerSocketAppenderBase}.
     * It overrides the parts that would otherwise try to open a real server socket.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        private final SSLComponent sslComponent;
        private final Context logbackContext;

        TestAppender(SSLComponent sslComponent, Context logbackContext) {
            this.sslComponent = sslComponent;
            this.logbackContext = logbackContext;
        }

        @Override
        protected SSLComponent getSsl() {
            return sslComponent;
        }

        @Override
        public Context getContext() {
            return logbackContext;
        }

        /**
         * Prevent the real server‑socket creation – the parent class calls this method
         * from {@code start()} after the socket factory has been set up.
         */
        @Override
        protected void startServer() {
            // no‑op for the test
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- mocks ---------------------------------------------------------
        SSLComponent mockSsl = Mockito.mock(SSLComponent.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);
        Context mockLogbackContext = Mockito.mock(Context.class);

        // ----- stub behaviour ------------------------------------------------
        Mockito.when(mockSsl.createContext(Mockito.any())).thenReturn(mockSslContext);
        Mockito.when(mockSsl.getParameters()).thenReturn(mockParams);
        Mockito.when(mockSslContext.getServerSocketFactory()).thenReturn(mockFactory);

        // ----- appender under test -------------------------------------------
        TestAppender appender = new TestAppender(mockSsl, mockLogbackContext);
        // any port works – the overridden startServer() prevents binding
        appender.setPort(0);

        // ----- exercise -------------------------------------------------------
        appender.start();

        // ----- verify interactions -------------------------------------------
        Mockito.verify(mockSsl).createContext(appender);
        Mockito.verify(mockSsl).getParameters();
        Mockito.verify(mockParams).setContext(mockLogbackContext);

        // ----- verify that the socketFactory field was populated ---------------
        Field socketFactoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactory = socketFactoryField.get(appender);
        assertNotNull("socketFactory should have been set", socketFactory);
        assertTrue("socketFactory should be a ConfigurableSSLServerSocketFactory",
                socketFactory instanceof ConfigurableSSLServerSocketFactory);

        // ----- verify that the appender reports being started ----------------
        assertTrue("Appender should be started after successful start()", appender.isStarted());
    }
}
