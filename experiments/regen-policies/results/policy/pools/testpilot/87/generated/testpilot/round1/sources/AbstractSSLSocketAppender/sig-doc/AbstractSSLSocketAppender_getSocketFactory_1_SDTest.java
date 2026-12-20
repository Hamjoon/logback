package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.SocketFactory;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSocketFactory_1_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that simply exposes the protected {@code getSocketFactory()} method for
     * testing.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        // expose the protected method
        SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }

        // abstract methods required by AbstractAppender – no‑op for the test
        @Override
        protected void append(Object eventObject) {
            // no operation
        }

        @Override
        public void start() {
            // no operation
        }

        @Override
        public void stop() {
            // no operation
        }
    }

    @Test
    public void testGetSocketFactory() throws Exception {
        // Arrange – create mocks for the SSL configuration objects
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Initialise the concrete appender and inject the mocks
        TestAppender appender = new TestAppender();
        appender.setSslConfiguration(mockSslConfig);
        appender.setSslParametersConfiguration(mockParamsConfig);

        // Act – obtain the socket factory via the exposed method
        SocketFactory socketFactory = appender.exposeGetSocketFactory();

        // Assert – the factory must be a ConfigurableSSLSocketFactory and must
        // hold the exact configuration instances we supplied.
        assertNotNull("SocketFactory should not be null", socketFactory);
        assertTrue("Factory should be an instance of ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);

        // Use reflection to verify the internal state of the factory
        Field sslConfigField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("sslConfiguration");
        sslConfigField.setAccessible(true);
        Object actualSslConfig = sslConfigField.get(socketFactory);
        assertSame("SSLConfiguration inside the factory must be the one set on the appender",
                mockSslConfig, actualSslConfig);

        Field paramsField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("sslParametersConfiguration");
        paramsField.setAccessible(true);
        Object actualParamsConfig = paramsField.get(socketFactory);
        assertSame("SSLParametersConfiguration inside the factory must be the one set on the appender",
                mockParamsConfig, actualParamsConfig);
    }
}
