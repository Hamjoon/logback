package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SDTest {

    // Concrete subclass exposing the protected method for testing
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        // expose the protected method as public for the test
        public ServerSocketFactory publicGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. Verify the default factory is returned when none is set
        ServerSocketFactory defaultFactory = ServerSocketFactory.getDefault();
        ServerSocketFactory returnedFactory = appender.publicGetServerSocketFactory();
        assertNotNull("Factory should not be null", returnedFactory);
        assertEquals("Should return the default ServerSocketFactory", defaultFactory, returnedFactory);

        // 2. Inject a mock factory via reflection and verify it is returned
        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);
        Field factoryField = AbstractServerSocketAppender.class.getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        factoryField.set(appender, mockFactory);

        ServerSocketFactory afterInjection = appender.publicGetServerSocketFactory();
        assertSame("Should return the injected mock ServerSocketFactory", mockFactory, afterInjection);
    }
}
