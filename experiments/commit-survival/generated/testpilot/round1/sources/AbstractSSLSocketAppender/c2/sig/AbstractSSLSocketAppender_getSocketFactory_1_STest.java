package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_STest {

    /**
     * Concrete subclass that makes the protected {@code getSocketFactory()} method
     * publicly accessible for the test.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        // dummy host/port – they are never used in this test
        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        /** expose the protected method */
        public ConfigurableSSLSocketFactory exposeGetSocketFactory() {
            return (ConfigurableSSLSocketFactory) super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange – create a mock SSLConfiguration that returns a mock socket factory
        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        Mockito.when(mockSslConfig.getSocketFactory()).thenReturn(mockFactory);

        // Create the appender and inject the mocked SSLConfiguration
        TestAppender appender = new TestAppender();
        appender.setSslConfiguration(mockSslConfig);

        // Act – retrieve the socket factory via the exposed method
        ConfigurableSSLSocketFactory returnedFactory = appender.exposeGetSocketFactory();

        // Assert – the returned factory must be the one supplied by the SSLConfiguration
        assertSame("The socket factory returned by getSocketFactory() should be the one provided by SSLConfiguration",
                mockFactory, returnedFactory);
    }
}
