package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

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
     * Concrete subclass that supplies the {@link SSLContext}, {@link SSLParametersConfiguration}
     * and {@link Context} required by {@link AbstractSSLSocketAppender}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        private final SSLContext sslContext;
        private final SSLParametersConfiguration parameters;
        private final Context context;

        TestAppender(SSLContext sslContext,
                     SSLParametersConfiguration parameters,
                     Context context) {
            this.sslContext = sslContext;
            this.parameters = parameters;
            this.context = context;
        }

        /* --------------------------------------------------------------------- *
         * Implementations required by AbstractSSLSocketAppender / its super‑type *
         * --------------------------------------------------------------------- */

        @Override
        public SSLContext getSslContext() {
            return sslContext;
        }

        @Override
        public SSLParametersConfiguration getParameters() {
            return parameters;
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

        // AbstractSocketAppender (the direct super‑class) defines an abstract
        // method named getPST().  The exact contract is not relevant for this
        // test – we simply provide a dummy implementation.
        @Override
        protected int getPST() {
            return 0;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        SSLContext mockSslContext = mock(SSLContext.class);
        SSLParametersConfiguration mockParams = mock(SSLParametersConfiguration.class);
        SSLSocketFactory mockDelegateFactory = mock(SSLSocketFactory.class);
        Context mockContext = mock(Context.class);

        // ----- Stubbing -------------------------------------------------------
        when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);

        // ----- Appender under test --------------------------------------------
        TestAppender appender = new TestAppender(mockSslContext, mockParams, mockContext);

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
