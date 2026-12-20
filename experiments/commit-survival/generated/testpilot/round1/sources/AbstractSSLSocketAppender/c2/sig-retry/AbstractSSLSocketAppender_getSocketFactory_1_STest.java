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
     * publicly accessible for the test and implements the abstract members of
     * {@link AbstractSSLSocketAppender}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        /** dummy host – never used in this test */
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        /** dummy port – never used in this test */
        @Override
        public int getPort() {
            return 0;
        }

        /** required abstract method from {@link AbstractSocketAppender} */
        @Override
        public String getPST() {
            // PST stands for “protocol”; any non‑null value is acceptable for the test
            return "TCP";
        }

        /** expose the protected method for verification */
        public ConfigurableSSLSocketFactory exposeGetSocketFactory() {
            return (ConfigurableSSLSocketFactory) super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange – create a mock SSLConfiguration that returns a mock socket factory
        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        Mockito.when(mockSslConfig.getSslSocketFactory()).thenReturn(mockFactory);

        // Create the appender and inject the mocked SSLConfiguration
        TestAppender appender = new TestAppender();
        appender.setSslConfiguration(mockSslConfig);

        // Act – retrieve the socket factory via the exposed method
        ConfigurableSSLSocketFactory returnedFactory = appender.exposeGetSocketFactory();

        // Assert – the returned factory must be the one supplied by the SSLConfiguration
        assertSame(
                "The socket factory returned by getSocketFactory() should be the one provided by SSLConfiguration",
                mockFactory,
                returnedFactory
        );
    }
}
