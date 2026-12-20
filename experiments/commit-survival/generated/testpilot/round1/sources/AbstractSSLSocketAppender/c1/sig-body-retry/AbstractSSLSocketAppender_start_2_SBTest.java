package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.PostProcessor;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@code start()} method of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppender_start_2_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Mock collaborators
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);

        // -----------------------------------------------------------------
        // Stub the SSLContext to return the mocked SSLSocketFactory
        // -----------------------------------------------------------------
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockFactory);

        // -----------------------------------------------------------------
        // Create a concrete SSLComponent that returns the mocked objects
        // -----------------------------------------------------------------
        SSLComponent testSslComponent = new SSLComponent() {
            @Override
            public SSLContext createContext(Context context) {
                return mockSslContext;
            }

            @Override
            public SSLParametersConfiguration getParameters() {
                return mockParams;
            }

            @Override
            public void setContext(Context context) {
                // no‑op for the test
            }
        };

        // -----------------------------------------------------------------
        // Create the concrete appender that uses the test SSLComponent
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender(testSslComponent);
        appender.setContext(mockContext);

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Verify that the appender is started (super.start() was called)
        // -----------------------------------------------------------------
        assertTrue("Appender should be started", appender.isStarted());

        // -----------------------------------------------------------------
        // Verify that the SSLParametersConfiguration received the context
        // -----------------------------------------------------------------
        Mockito.verify(mockParams).setContext(appender.getContext());

        // -----------------------------------------------------------------
        // Retrieve the private socketFactory field via reflection
        // -----------------------------------------------------------------
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactoryObj = socketFactoryField.get(appender);
        assertNotNull("socketFactory should be set", socketFactoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                socketFactoryObj instanceof ConfigurableSSLSocketFactory);

        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) socketFactoryObj;

        // -----------------------------------------------------------------
        // Verify that the underlying SSLSocketFactory is the mock we supplied
        // -----------------------------------------------------------------
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("socketFactory");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(configurableFactory);
        assertSame("Underlying SSLSocketFactory should be the mock",
                mockFactory, delegate);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * exposing the required abstract members for the test.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        private final SSLComponent sslComponent;

        TestAppender(SSLComponent sslComponent) {
            this.sslComponent = sslComponent;
        }

        @Override
        public SSLComponent getSsl() {
            return sslComponent;
        }

        @Override
        protected PostProcessor getPST() {
            // No post‑processor needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }
}
