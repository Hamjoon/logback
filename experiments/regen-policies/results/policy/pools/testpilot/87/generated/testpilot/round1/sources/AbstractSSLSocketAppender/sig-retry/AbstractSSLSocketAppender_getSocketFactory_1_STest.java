package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import java.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_STest {

    /**
     * Minimal concrete subclass that exposes the protected {@code getSocketFactory()}
     * method for testing and provides the required abstract members.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        /** expose the protected method */
        SocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }

        /** expose the protected setters so the test can configure the appender */
        void setSslConfigurationPublic(SSLConfiguration cfg) {
            this.setSslConfiguration(cfg);
        }

        void setSslParametersConfigurationPublic(SSLParametersConfiguration cfg) {
            this.setSslParametersConfiguration(cfg);
        }

        /** required abstract method from {@link AbstractSSLSocketAppender} */
        @Override
        protected void append(Object eventObject) {
            // no‑op for the test
        }

        /** required abstract method from {@link AbstractSocketAppender} */
        @Override
        protected PatternLayoutEncoder getPST() {
            // not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange
        TestAppender appender = new TestAppender();

        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        Mockito.when(mockSslConfig.getSocketFactory()).thenReturn(mockFactory);

        SSLParametersConfiguration paramsConfig = new SSLParametersConfiguration();

        // Use the public wrappers to configure the appender
        appender.setSslConfigurationPublic(mockSslConfig);
        appender.setSslParametersConfigurationPublic(paramsConfig);

        // Act
        SocketFactory result = appender.getSocketFactoryPublic();

        // Assert
        assertSame(
                "The socket factory returned by getSocketFactory() should be the one from SSLConfiguration",
                mockFactory,
                result);
        Mockito.verify(mockSslConfig).getSocketFactory();
    }
}
