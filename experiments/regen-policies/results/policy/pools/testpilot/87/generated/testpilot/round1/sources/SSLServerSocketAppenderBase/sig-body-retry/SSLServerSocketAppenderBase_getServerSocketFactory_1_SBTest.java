package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getServerSocketFactory_1_SBTest {

    /**
     * A minimal concrete subclass that exposes the protected {@code getServerSocketFactory()}
     * method for testing.  It extends the concrete {@link SSLServerSocketAppender}
     * (which already implements all abstract members of {@link SSLServerSocketAppenderBase}),
     * so we only need to add the public wrapper.
     */
    private static class TestAppender extends SSLServerSocketAppender {
        // expose the protected method via a public wrapper
        public ServerSocketFactory exposeGetServerSocketFactory() {
            return super.getServerSocketFactory();
        }

        // The SSLComponent methods are already implemented in the superclass,
        // but we keep them here to make the test class self‑contained and explicit.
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
