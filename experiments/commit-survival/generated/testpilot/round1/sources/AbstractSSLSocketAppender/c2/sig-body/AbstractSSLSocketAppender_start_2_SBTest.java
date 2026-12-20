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

public class AbstractSSLSocketAppender_start_2_SBTest {

    /**
     * Verify that {@link AbstractSSLSocketAppender#start()} creates a {@link ConfigurableSSLSocketFactory},
     * assigns it to the protected {@code socketFactory} field and marks the appender as started.
     */
    @Test
    public void testStart() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // concrete subclass – AbstractSSLSocketAppender is generic, we use Object as the event type
        class TestAppender extends AbstractSSLSocketAppender<Object> {
            // no additional behaviour required for this test
        }

        TestAppender appender = new TestAppender();

        // mock Logback context (required for parameters.setContext(..))
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);

        // mock SSLComponent and its collaborators
        SSLComponent mockSslComponent = Mockito.mock(SSLComponent.class);
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockDelegateFactory = Mockito.mock(SSLSocketFactory.class);

        // configure the mock interactions
        Mockito.when(mockSslComponent.createContext(appender)).thenReturn(mockSslContext);
        Mockito.when(mockSslComponent.getParameters()).thenReturn(mockParameters);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);

        // inject the mocked SSLComponent into the appender (field is protected)
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        sslField.set(appender, mockSslComponent);

        // ----- Act -----------------------------------------------------------
        appender.start();

        // ----- Assert --------------------------------------------------------
        // 1. The appender must be marked as started (super.start() was invoked)
        assertTrue("Appender should be started", appender.isStarted());

        // 2. The socketFactory field must be a ConfigurableSSLSocketFactory wrapping the mock delegate
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object socketFactoryObj = sfField.get(appender);
        assertNotNull("socketFactory should not be null", socketFactoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                socketFactoryObj instanceof ConfigurableSSLSocketFactory);

        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) socketFactoryObj;

        // 3. The underlying delegate factory inside ConfigurableSSLSocketFactory must be the mock we supplied
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("socketFactory");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(configurableFactory);
        assertSame("Delegate SSLSocketFactory should be the mock returned by SSLContext",
                mockDelegateFactory, delegate);

        // 4. SSLParametersConfiguration#setContext must have been called with the appender's context
        Mockito.verify(mockParameters).setContext(mockContext);
    }
}
