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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link AbstractSSLSocketAppender#start()} method.
 */
public class AbstractSSLSocketAppender_start_2_SBDTest {

    /**
     * Concrete subclass that exposes the protected members needed for the test.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        private final SSLComponent sslComponent;
        private final Context context;
        private String errorMsg;
        private Throwable error;

        TestAppender(SSLComponent sslComponent, Context context) {
            this.sslComponent = sslComponent;
            this.context = context;
        }

        @Override
        public SSLComponent getSsl() {               // made public to match the super‑type
            return sslComponent;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addError(String msg, Throwable ex) { // made public to match ContextAware
            this.errorMsg = msg;
            this.error = ex;
        }

        // AbstractSocketAppender requires this method – a no‑op implementation is sufficient for the test
        @Override
        protected String getPST() {
            return null;
        }

        String getErrorMsg() {
            return errorMsg;
        }

        Throwable getError() {
            return error;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        SSLComponent mockSslComponent = Mockito.mock(SSLComponent.class);
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockDelegateFactory = Mockito.mock(SSLSocketFactory.class);
        Context mockContext = Mockito.mock(Context.class);

        // ----- Stubbing -------------------------------------------------------
        Mockito.when(mockSslComponent.createContext(Mockito.any(Context.class)))
                .thenReturn(mockSslContext);
        Mockito.when(mockSslComponent.getParameters())
                .thenReturn(mockParameters);
        Mockito.when(mockSslContext.getSocketFactory())
                .thenReturn(mockDelegateFactory);
        // setContext is void – just verify later that it was called

        // ----- Appender under test --------------------------------------------
        TestAppender appender = new TestAppender(mockSslComponent, mockContext);

        // ----- Exercise -------------------------------------------------------
        appender.start();

        // ----- Verify interactions --------------------------------------------
        Mockito.verify(mockParameters).setContext(mockContext);
        // No error should have been recorded
        assertThat(appender.getError(), nullValue());

        // ----- Verify state ----------------------------------------------------
        // The appender should be marked as started (super.start() was called)
        assertTrue(appender.isStarted());

        // The socketFactory field must be a ConfigurableSSLSocketFactory wrapping the delegate
        Field socketFactoryField = AbstractSSLSocketAppender.class
                .getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactoryObj = socketFactoryField.get(appender);
        assertThat(socketFactoryObj, instanceOf(ConfigurableSSLSocketFactory.class));

        ConfigurableSSLSocketFactory configurableFactory =
                (ConfigurableSSLSocketFactory) socketFactoryObj;

        // Verify that the delegate inside ConfigurableSSLSocketFactory is the mock we supplied
        Field delegateField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("delegate");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(configurableFactory);
        assertThat(delegate, sameInstance(mockDelegateFactory));
    }
}
