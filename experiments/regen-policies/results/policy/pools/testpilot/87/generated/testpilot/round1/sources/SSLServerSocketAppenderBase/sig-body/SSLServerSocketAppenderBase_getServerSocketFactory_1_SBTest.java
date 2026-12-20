package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getServerSocketFactory_1_SBTest {

    /**
     * A minimal concrete subclass that exposes the protected {@code getServerSocketFactory()}
     * method for testing.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {
        // expose the protected method via a public wrapper
        public ServerSocketFactory exposeGetServerSocketFactory() {
            return super.getServerSocketFactory();
        }

        // The abstract methods from SSLComponent must be implemented, but they are not used in this test.
        @Override
        public void setSslConfiguration(SSLConfiguration sslConfiguration) {
            // no‑op for this test
        }

        @Override
        public SSLConfiguration getSslConfiguration() {
            return null;
        }

        @Override
        public void setSslParametersConfiguration(SSLParametersConfiguration sslParametersConfiguration) {
            // no‑op for this test
        }

        @Override
        public SSLParametersConfiguration getSslParametersConfiguration() {
            return null;
        }

        @Override
        public void setSslComponent(SSLComponent sslComponent) {
            // no‑op for this test
        }

        @Override
        public SSLComponent getSslComponent() {
            return null;
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Create the test appender instance
        TestAppender appender = new TestAppender();

        // Initially the protected field should be null
        assertNull("socketFactory should be null before any assignment",
                appender.exposeGetServerSocketFactory());

        // Create a mock ServerSocketFactory
        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);

        // Use reflection to set the protected 'socketFactory' field
        Field socketFactoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(appender, mockFactory);

        // Verify that the getter returns the same instance we injected
        ServerSocketFactory returnedFactory = appender.exposeGetServerSocketFactory();
        assertSame("getServerSocketFactory should return the injected socketFactory",
                mockFactory, returnedFactory);
    }
}
