package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Fixed version of the test that verifies {@link SSLServerSocketAppenderBase#start()}.
 * <p>
 * The original test failed because:
 * <ul>
 *   <li>The abstract method {@code getPST()} from {@link AbstractServerSocketAppender}
 *       was not implemented.</li>
 *   <li>{@code getSsl()} was overridden with weaker (protected) visibility.</li>
 *   <li>The {@code SSLComponent} interface does not define {@code createContext(...)} or
 *       {@code getParameters()} – the correct methods are {@code getSSLContext()} and
 *       {@code getParameters()}.</li>
 *   <li>Stubbing/verification used the wrong method signatures.</li>
 * </ul>
 * This version aligns the test with the real Logback API.
 */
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

        /** The appender implements {@link SSLComponent} via delegation. */
        @Override
        public SSLComponent getSsl() {
            return sslComponent;
        }

        @Override
        public Context getContext() {
            return logbackContext;
        }

        /** Required abstract method from {@link AbstractServerSocketAppender}. */
        @Override
        public String getPST() {
            // The concrete value is irrelevant for this test.
            return "test-protocol";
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
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        Context mockLogbackContext = Mockito.mock(Context.class);
        // a dummy SSLContext – the concrete type is not used by the test logic
        javax.net.ssl.SSLContext mockSslContext = Mockito.mock(javax.net.ssl.SSLContext.class);

        // ----- stub behaviour ------------------------------------------------
        Mockito.when(mockSsl.getSSLContext()).thenReturn(mockSslContext);
        Mockito.when(mockSsl.getParameters()).thenReturn(mockParams);

        // ----- appender under test -------------------------------------------
        TestAppender appender = new TestAppender(mockSsl, mockLogbackContext);
        // any port works – the overridden startServer() prevents binding
        appender.setPort(0);

        // ----- exercise -------------------------------------------------------
        appender.start();

        // ----- verify interactions -------------------------------------------
        Mockito.verify(mockSsl).getSSLContext();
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
