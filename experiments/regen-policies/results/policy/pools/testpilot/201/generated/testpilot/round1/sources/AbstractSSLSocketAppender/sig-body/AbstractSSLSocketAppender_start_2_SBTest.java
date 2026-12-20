package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link AbstractSSLSocketAppender#start()} method.
 */
public class AbstractSSLSocketAppender_start_2_SBTest {

    /**
     * Concrete subclass that allows injection of the {@link SSLComponent} and {@link Context}
     * used by the abstract base class.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        private final SSLComponent sslComponent;
        private final Context context;

        TestAppender(SSLComponent sslComponent, Context context) {
            this.sslComponent = sslComponent;
            this.context = context;
        }

        @Override
        protected SSLComponent getSsl() {
            return sslComponent;
        }

        @Override
        public Context getContext() {
            return context;
        }

        // AbstractAppender requires an implementation of append().
        @Override
        protected void append(Object eventObject) {
            // No‑op for this test.
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        SSLComponent mockSsl = mock(SSLComponent.class);
        SSLContext mockSslContext = mock(SSLContext.class);
        SSLParametersConfiguration mockParams = mock(SSLParametersConfiguration.class);
        SSLSocketFactory mockDelegateFactory = mock(SSLSocketFactory.class);
        Context mockContext = mock(Context.class);

        // ----- Stubbing -------------------------------------------------------
        when(mockSsl.createContext(any(AbstractSSLSocketAppender.class))).thenReturn(mockSslContext);
        when(mockSsl.getParameters()).thenReturn(mockParams);
        when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);

        // ----- Appender under test --------------------------------------------
        TestAppender appender = new TestAppender(mockSsl, mockContext);

        // ----- Exercise -------------------------------------------------------
        appender.start();

        // ----- Verify interactions --------------------------------------------
        // SSLParametersConfiguration#setContext must be called with the appender's context.
        verify(mockParams, times(1)).setContext(mockContext);

        // The appender must be marked as started (calls super.start()).
        assertTrue("Appender should be started", appender.isStarted());

        // The socketFactory field must be initialised with a ConfigurableSSLSocketFactory
        // that wraps the delegate factory returned by the mocked SSLContext.
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactoryObj = socketFactoryField.get(appender);
        assertNotNull("socketFactory should not be null", socketFactoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                socketFactoryObj instanceof ConfigurableSSLSocketFactory);

        // Verify that the delegate inside ConfigurableSSLSocketFactory is the mock we supplied.
        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) socketFactoryObj;
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(configurableFactory);
        assertSame("Delegate SSLSocketFactory should be the mock returned by SSLContext",
                mockDelegateFactory, delegate);
    }
}
