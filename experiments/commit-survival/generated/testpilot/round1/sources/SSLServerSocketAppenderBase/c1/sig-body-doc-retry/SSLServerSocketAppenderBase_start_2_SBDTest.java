package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocketFactory;
import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link SSLServerSocketAppenderBase#start()} method.
 */
public class SSLServerSocketAppenderBase_start_2_SBDTest {

    /**
     * Verifies that {@code start()} creates the SSL context, configures the
     * {@link SSLParametersConfiguration}, builds a {@link ConfigurableSSLServerSocketFactory},
     * stores it in the {@code socketFactory} field and finally marks the appender as started.
     */
    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        SSLComponent mockSslComponent = Mockito.mock(SSLComponent.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLServerSocketFactory mockSslServerSocketFactory = Mockito.mock(SSLServerSocketFactory.class);
        Context mockContext = Mockito.mock(Context.class);

        // ----- Stubbing -------------------------------------------------------
        Mockito.when(mockSslComponent.getSslContext()).thenReturn(mockSslContext);
        Mockito.when(mockSslComponent.getParameters()).thenReturn(mockParameters);
        Mockito.when(mockSslContext.getServerSocketFactory()).thenReturn(mockSslServerSocketFactory);

        // ----- Concrete appender ---------------------------------------------
        // Minimal concrete subclass needed for testing.
        class TestAppender extends SSLServerSocketAppenderBase {
            private final SSLComponent sslComponent;
            private final Context context;

            TestAppender(SSLComponent sslComponent, Context context) {
                this.sslComponent = sslComponent;
                this.context = context;
            }

            @Override
            public SSLComponent getSsl() {
                return sslComponent;
            }

            @Override
            public Context getContext() {
                return context;
            }

            // AbstractServerSocketAppender requires a concrete port implementation.
            @Override
            protected int getPort() {
                return 0; // dummy value – the test never opens a real socket
            }
        }

        TestAppender appender = Mockito.spy(new TestAppender(mockSslComponent, mockContext));

        // ----- Exercise -------------------------------------------------------
        appender.start();

        // ----- Verify interactions --------------------------------------------
        // parameters.setContext(context) must be called once
        Mockito.verify(mockParameters).setContext(mockContext);

        // No error should be added
        Mockito.verify(appender, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // ----- Verify state ----------------------------------------------------
        // The appender must be marked as started (inherited from AppenderBase)
        assertTrue("Appender should be started", appender.isStarted());

        // The protected field 'socketFactory' must hold a ConfigurableSSLServerSocketFactory
        Field socketFactoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactory = socketFactoryField.get(appender);
        assertThat(socketFactory, instanceOf(ConfigurableSSLServerSocketFactory.class));
    }
}
