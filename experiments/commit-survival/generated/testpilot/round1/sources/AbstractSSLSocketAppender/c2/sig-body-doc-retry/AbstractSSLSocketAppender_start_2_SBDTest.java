package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link AbstractSSLSocketAppender#start()} method.
 */
public class AbstractSSLSocketAppender_start_2_SBDTest {

    @Test
    public void testStart() throws Exception {
        // ----- Mocks for the SSL infrastructure -----
        SSLComponent mockSslComponent = mock(SSLComponent.class);
        SSLParametersConfiguration mockParameters = mock(SSLParametersConfiguration.class);
        SSLContext mockSslContext = mock(SSLContext.class);
        SSLSocketFactory mockDelegateFactory = mock(SSLSocketFactory.class);
        Context mockContext = mock(Context.class);

        // configure the mock behaviour
        when(mockSslComponent.getParameters()).thenReturn(mockParameters);
        when(mockSslComponent.createContext(any(SSLParametersConfiguration.class))).thenReturn(mockSslContext);
        when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);

        // ----- Concrete appender used for the test -----
        class TestAppender extends AbstractSSLSocketAppender<Object> {
            private boolean errorAdded = false;
            private String errorMessage = null;
            private Throwable errorCause = null;

            @Override
            public SSLComponent getSsl() {
                return mockSslComponent;
            }

            @Override
            public Context getContext() {
                return mockContext;
            }

            @Override
            public void addError(String msg, Throwable ex) {
                errorAdded = true;
                errorMessage = msg;
                errorCause = ex;
            }

            // AbstractSocketAppender requires an Encoder – we can return null for the purpose of this test
            @Override
            public Encoder<Object> getEncoder() {
                return null;
            }

            // AbstractSocketAppender also defines a method called getPST (PatternLayoutEncoder) in older versions.
            // Returning null satisfies the compiler regardless of the exact return type.
            @Override
            public Object getPST() {
                return null;
            }

            boolean isErrorAdded() {
                return errorAdded;
            }

            String getErrorMessage() {
                return errorMessage;
            }

            Throwable getErrorCause() {
                return errorCause;
            }
        }

        TestAppender appender = new TestAppender();

        // ----- Execute the method under test -----
        appender.start();

        // ----- Verify that no error was reported -----
        assertFalse("Appender should not have added an error", appender.isErrorAdded());

        // ----- Verify that the appender is started (super.start() was called) -----
        assertTrue("Appender should be started", appender.isStarted());

        // ----- Verify that SSL parameters received the context -----
        verify(mockParameters, times(1)).setContext(mockContext);

        // ----- Verify that the socketFactory field was populated correctly -----
        // The field is protected; we can access it via reflection.
        java.lang.reflect.Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object socketFactoryObj = sfField.get(appender);
        assertNotNull("socketFactory should have been set", socketFactoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                socketFactoryObj instanceof ConfigurableSSLSocketFactory);

        // ----- Verify that the ConfigurableSSLSocketFactory wraps the delegate factory -----
        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) socketFactoryObj;
        java.lang.reflect.Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("socketFactory");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(configurableFactory);
        assertSame("The underlying SSLSocketFactory should be the mock delegate",
                mockDelegateFactory, delegate);
    }
}
