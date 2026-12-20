package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import java.net.SocketFactory;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSocketFactory_1_SDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getSocketFactory()}
     * method for testing.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        /** expose the protected method */
        SocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange – create the appender and give it a known SSL configuration
        TestAppender appender = new TestAppender();
        SSLConfiguration sslConfig = new SSLConfiguration();
        // (no further configuration is required for the purpose of this test)
        appender.setSslConfiguration(sslConfig);

        // Act – obtain the socket factory via the public wrapper
        SocketFactory factory = appender.getSocketFactoryPublic();

        // Assert – the factory must be non‑null and of the expected concrete type
        assertNotNull("SocketFactory should not be null", factory);
        assertTrue("Factory should be a ConfigurableSSLSocketFactory",
                factory instanceof ConfigurableSSLSocketFactory);

        // The ConfigurableSSLSocketFactory should hold the same SSLConfiguration instance
        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) factory;
        assertSame("The SSLConfiguration inside the factory must be the one set on the appender",
                sslConfig, configurableFactory.getSslConfiguration());
    }
}
