package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractSSLSocketAppender_start_2_SBDTest {

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        // mock the Logback Context
        Context mockContext = mock(Context.class);

        // mock the SSLComponent that the appender will delegate to
        SSLComponent mockSslComponent = mock(SSLComponent.class);

        // mock the SSLParametersConfiguration returned by the component
        SSLParametersConfiguration mockParameters = mock(SSLParametersConfiguration.class);
        when(mockSslComponent.getParameters()).thenReturn(mockParameters);

        // mock the SSLContext that the component creates
        SSLContext mockSslContext = mock(SSLContext.class);
        when(mockSslComponent.createContext(any())).thenReturn(mockSslContext);

        // mock the underlying SSLSocketFactory that the SSLContext returns
        SSLSocketFactory mockUnderlyingFactory = mock(SSLSocketFactory.class);
        when(mockSslContext.getSocketFactory()).thenReturn(mockUnderlyingFactory);

        // ----- Concrete appender ---------------------------------------------
        // a minimal concrete subclass that supplies the mocked collaborators
        class TestAppender extends AbstractSSLSocketAppender<Object> {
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
        }

        TestAppender appender = new TestAppender(mockSslComponent, mockContext);

        // ----- Exercise -------------------------------------------------------
        appender.start();

        // ----- Verify ---------------------------------------------------------
        // 1. parameters.setContext(context) must have been called exactly once
        verify(mockParameters, times(1)).setContext(mockContext);

        // 2. The appender must be started (super.start() was invoked)
        assertTrue("Appender should be started", appender.isStarted());

        // 3. The socketFactory field must be a ConfigurableSSLSocketFactory wrapping the mockUnderlyingFactory
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactoryObj = socketFactoryField.get(appender);
        assertNotNull("socketFactory should not be null", socketFactoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                socketFactoryObj instanceof ConfigurableSSLSocketFactory);
        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) socketFactoryObj;

        // The underlying factory inside ConfigurableSSLSocketFactory is the one we mocked
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(configurableFactory);
        assertSame("Underlying SSLSocketFactory must be the mock we supplied",
                mockUnderlyingFactory, delegate);

        // 4. No error should have been added – addError is protected in the superclass,
        //    we verify that the appender's status manager (if any) received no error messages.
        //    Since we did not inject a real StatusManager, the simplest check is that
        //    no exception was thrown and the test reaches this point.
    }
}
