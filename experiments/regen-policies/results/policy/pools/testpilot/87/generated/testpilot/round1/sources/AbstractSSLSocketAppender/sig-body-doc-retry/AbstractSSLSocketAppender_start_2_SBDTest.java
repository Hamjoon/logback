package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AbstractSSLSocketAppender_start_2_SBDTest {

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        // mock the Logback Context
        Context mockContext = mock(Context.class);

        // mock the SSLParametersConfiguration that the component will return
        SSLParametersConfiguration mockParameters = mock(SSLParametersConfiguration.class);

        // mock the SSLContext that the component creates
        SSLContext mockSslContext = mock(SSLContext.class);

        // mock the underlying SSLSocketFactory that the SSLContext returns
        SSLSocketFactory mockUnderlyingFactory = mock(SSLSocketFactory.class);
        when(mockSslContext.getSocketFactory()).thenReturn(mockUnderlyingFactory);

        // mock the SSLComponent – we only need to stub the two methods that
        // AbstractSSLSocketAppender.start() invokes
        SSLComponent mockSslComponent = mock(SSLComponent.class);
        when(mockSslComponent.getParameters()).thenReturn(mockParameters);
        // the real method name in Logback is createSSLContext(Context)
        when(mockSslComponent.createSSLContext(any(Context.class))).thenReturn(mockSslContext);

        // ----- Concrete appender ---------------------------------------------
        // a minimal concrete subclass that supplies the mocked collaborators
        class TestAppender extends AbstractSSLSocketAppender<Object> {
            private final SSLComponent sslComponent;
            private final Context context;

            TestAppender(SSLComponent sslComponent, Context context) {
                this.sslComponent = sslComponent;
                this.context = context;
            }

            // AbstractSSLSocketAppender declares this method as public
            @Override
            public SSLComponent getSsl() {
                return sslComponent;
            }

            @Override
            public Context getContext() {
                return context;
            }

            // AbstractSocketAppender (the superclass of AbstractSSLSocketAppender)
            // defines an abstract method named getPST().  The exact contract is not
            // relevant for this test, so we provide a trivial implementation.
            @Override
            public int getPST() {
                return 0;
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
    }
}
