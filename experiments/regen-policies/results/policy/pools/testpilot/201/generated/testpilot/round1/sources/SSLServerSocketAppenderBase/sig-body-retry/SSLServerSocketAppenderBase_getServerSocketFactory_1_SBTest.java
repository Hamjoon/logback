package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getServerSocketFactory_1_SBTest {

    /**
     * A minimal concrete subclass of {@link SSLServerSocketAppenderBase} that
     * exposes the protected {@code getServerSocketFactory()} method for testing
     * and satisfies all abstract contracts of the super‑classes.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> implements SSLComponent {

        // -----------------------------------------------------------------
        // AbstractServerSocketAppender requires this method – a stub is enough
        // for the purpose of the test.
        // -----------------------------------------------------------------
        @Override
        protected PatternLayoutEncoder getPST() {
            // No encoder is needed for this test, so we simply return null.
            return null;
        }

        // -----------------------------------------------------------------
        // SSLServerSocketAppenderBase requires this method – not used here.
        // -----------------------------------------------------------------
        @Override
        protected String getRemoteHost(Object event) {
            return null; // not used in this test
        }

        // Expose the protected method as public for the test
        public ServerSocketFactory exposeGetServerSocketFactory() {
            return super.getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Create a mock ServerSocketFactory
        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);

        // Instantiate the concrete test appender
        TestAppender appender = new TestAppender();

        // Use reflection to set the protected 'socketFactory' field
        Field socketFactoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(appender, mockFactory);

        // Verify that the exposed method returns the same instance we set
        ServerSocketFactory returnedFactory = appender.exposeGetServerSocketFactory();
        assertSame("The returned ServerSocketFactory should be the one that was set",
                mockFactory, returnedFactory);

        // Reset the field to null and verify that the method returns null
        socketFactoryField.set(appender, null);
        assertNull("When socketFactory is null, getServerSocketFactory should return null",
                appender.exposeGetServerSocketFactory());
    }
}
