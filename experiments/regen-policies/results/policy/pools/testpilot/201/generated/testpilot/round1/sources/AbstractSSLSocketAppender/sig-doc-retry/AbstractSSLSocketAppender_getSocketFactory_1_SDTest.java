package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import javax.net.SocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSocketFactory_1_SDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getSocketFactory()}
     * method and the {@code setSslConfiguration(...)} setter for testing.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        /** expose the protected method */
        SocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }

        /** expose the protected setter */
        void setSslConfigurationPublic(SSLConfiguration cfg) {
            super.setSslConfiguration(cfg);
        }

        /** AbstractSocketAppender requires this method – a dummy implementation is enough */
        @Override
        protected java.io.OutputStream getPST() {
            // The socket appender never reaches this method in the current test,
            // so returning null is acceptable.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testGetSocketFactory() throws Exception {
        // Arrange – create the appender and give it a known SSL configuration
        TestAppender appender = new TestAppender();
        SSLConfiguration sslConfig = new SSLConfiguration(); // default configuration is fine
        appender.setSslConfigurationPublic(sslConfig);

        // Act – obtain the socket factory via the public wrapper
        SocketFactory factory = appender.getSocketFactoryPublic();

        // Assert – the factory must be non‑null and of the expected concrete type
        assertNotNull("SocketFactory should not be null", factory);
        assertTrue("Factory should be a ConfigurableSSLSocketFactory",
                factory instanceof ConfigurableSSLSocketFactory);

        // Verify that the ConfigurableSSLSocketFactory holds the same SSLConfiguration instance
        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) factory;

        // The SSLConfiguration field is package‑private; use reflection to read it
        Field cfgField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        SSLConfiguration insideConfig = (SSLConfiguration) cfgField.get(configurableFactory);

        assertSame("The SSLConfiguration inside the factory must be the one set on the appender",
                sslConfig, insideConfig);
    }
}
