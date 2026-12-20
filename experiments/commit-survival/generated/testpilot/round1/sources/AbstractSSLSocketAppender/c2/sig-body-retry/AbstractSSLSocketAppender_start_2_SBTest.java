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

/**
 * Fixed version of the original test. The concrete {@code TestAppender} now implements the
 * missing abstract method {@code getPST()} from {@link AbstractSocketAppender}. In addition,
 * a concrete {@code TestSSLComponent} subclass is used instead of a mock because the
 * required methods are {@code protected} in the real {@code SSLComponent} class and therefore
 * cannot be stubbed with Mockito.
 */
public class AbstractSSLSocketAppender_start_2_SBTest {

    /**
     * Verify that {@link AbstractSSLSocketAppender#start()} creates a {@link ConfigurableSSLSocketFactory},
     * assigns it to the protected {@code socketFactory} field and marks the appender as started.
     */
    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1. Concrete appender – we only need to satisfy the abstract contract
        // -----------------------------------------------------------------
        class TestAppender extends AbstractSSLSocketAppender<Object> {
            // AbstractSocketAppender declares an abstract method getPST().
            // For the purpose of this test a simple stub returning null is sufficient.
            @Override
            public Object getPST() {
                return null;
            }
        }

        TestAppender appender = new TestAppender();

        // -----------------------------------------------------------------
        // 2. Mock Logback context (required for parameters.setContext(..))
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);

        // -----------------------------------------------------------------
        // 3. Mock SSL collaborators
        // -----------------------------------------------------------------
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockDelegateFactory = Mockito.mock(SSLSocketFactory.class);

        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);

        // -----------------------------------------------------------------
        // 4. Concrete SSLComponent that delegates to the mocks
        // -----------------------------------------------------------------
        class TestSSLComponent extends SSLComponent {
            private final SSLContext sslContext;
            private final SSLParametersConfiguration parameters;

            TestSSLComponent(SSLContext sslContext, SSLParametersConfiguration parameters) {
                this.sslContext = sslContext;
                this.parameters = parameters;
            }

            @Override
            protected SSLContext createContext(AbstractSSLSocketAppender<?> appender) {
                // The real implementation would create a context based on the appender's
                // configuration. For the test we simply return the mocked context.
                return sslContext;
            }

            @Override
            protected SSLParametersConfiguration getParameters() {
                return parameters;
            }
        }

        TestSSLComponent testSslComponent = new TestSSLComponent(mockSslContext, mockParameters);

        // -----------------------------------------------------------------
        // 5. Inject the SSLComponent into the appender (field is protected)
        // -----------------------------------------------------------------
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        sslField.set(appender, testSslComponent);

        // -----------------------------------------------------------------
        // 6. Execute the code under test
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // 7. Assertions
        // -----------------------------------------------------------------
        // 7.1. The appender must be marked as started (super.start() was invoked)
        assertTrue("Appender should be started", appender.isStarted());

        // 7.2. The socketFactory field must be a ConfigurableSSLSocketFactory wrapping the mock delegate
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object socketFactoryObj = sfField.get(appender);
        assertNotNull("socketFactory should not be null", socketFactoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                socketFactoryObj instanceof ConfigurableSSLSocketFactory);

        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) socketFactoryObj;

        // 7.3. The underlying delegate factory inside ConfigurableSSLSocketFactory must be the mock we supplied
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("socketFactory");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(configurableFactory);
        assertSame("Delegate SSLSocketFactory should be the mock returned by SSLContext",
                mockDelegateFactory, delegate);

        // 7.4. SSLParametersConfiguration#setContext must have been called with the appender's context
        Mockito.verify(mockParameters).setContext(mockContext);
    }
}
