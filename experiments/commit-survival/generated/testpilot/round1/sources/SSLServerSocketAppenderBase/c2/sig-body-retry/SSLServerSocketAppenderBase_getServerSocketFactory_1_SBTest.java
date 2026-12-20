package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLServerSocketAppenderBase#getServerSocketFactory()}.
 */
public class SSLServerSocketAppenderBase_getServerSocketFactory_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getServerSocketFactory}
     * and allows the {@code socketFactory} field to be set via reflection.
     */
    private static class TestAppender extends SSLServerSocketAppender {

        /** expose the protected method */
        ServerSocketFactory exposeGetServerSocketFactory() {
            return super.getServerSocketFactory();
        }

        /** set the private {@code socketFactory} field of the superclass */
        void setSocketFactory(ServerSocketFactory factory) {
            try {
                Field f = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
                f.setAccessible(true);
                f.set(this, factory);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // The concrete class already implements start/stop, but we override them
        // to keep the test lightweight.
        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }
    }

    @Test
    public void testGetServerSocketFactory() {
        // Arrange: create a mock ServerSocketFactory and inject it into the appender
        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);
        TestAppender appender = new TestAppender();
        appender.setSocketFactory(mockFactory);

        // Act: retrieve the factory via the protected method
        ServerSocketFactory returnedFactory = appender.exposeGetServerSocketFactory();

        // Assert: the returned instance is the same one that was injected
        assertThat("Returned ServerSocketFactory should be the same instance that was set",
                returnedFactory, Matchers.sameInstance(mockFactory));
    }
}
