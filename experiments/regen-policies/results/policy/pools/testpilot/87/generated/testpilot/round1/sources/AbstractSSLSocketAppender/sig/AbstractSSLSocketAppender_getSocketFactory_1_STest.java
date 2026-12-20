package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_STest {

    /**
     * Minimal concrete subclass that exposes the protected {@code getSocketFactory()}
     * method for testing.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        // expose the protected method
        ConfigurableSSLSocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }

        // AbstractSSLSocketAppender requires an implementation of append()
        @Override
        protected void append(Object eventObject) {
            // no‑op for the test
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange: create a test appender and mock the SSL configuration
        TestAppender appender = new TestAppender();

        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        Mockito.when(mockSslConfig.getSocketFactory()).thenReturn(mockFactory);

        SSLParametersConfiguration paramsConfig = new SSLParametersConfiguration();

        appender.setSslConfiguration(mockSslConfig);
        appender.setSslParametersConfiguration(paramsConfig);

        // Act: invoke the method under test
        ConfigurableSSLSocketFactory result = appender.getSocketFactoryPublic();

        // Assert: the returned factory is exactly the one supplied by the mock SSLConfiguration
        assertSame("The socket factory returned by getSocketFactory() should be the one from SSLConfiguration",
                mockFactory, result);
        // Verify interaction with the mock
        Mockito.verify(mockSslConfig).getSocketFactory();
    }
}
