package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.io.OutputStream;
import java.io.PrintStream;
import javax.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getSocketFactory()}.
 */
public class AbstractSocketAppender_getSocketFactory_6_STest {

    // Minimal concrete subclass to expose the protected method.
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        protected OutputStream getOutputStream() {
            // not used in this test
            return null;
        }

        // The version of AbstractSocketAppender used in the test suite
        // declares an additional abstract method getPST().
        @Override
        protected PrintStream getPST() {
            // not used in this test
            return null;
        }
    }

    @Test
    public void testGetSocketFactory() {
        // 1. When no custom factory is set, the default (non‑SSL) factory must be returned.
        TestAppender appender = new TestAppender();
        appender.setSsl(false);               // ensure we are in the non‑SSL branch
        appender.setSocketFactory(null);      // explicit – the default should be used
        SocketFactory defaultFactory = appender.getSocketFactory();
        assertNotNull("Default socket factory should not be null", defaultFactory);
        assertEquals("Should return the JVM default SocketFactory",
                SocketFactory.getDefault().getClass(),
                defaultFactory.getClass());

        // 2. When a custom factory is supplied, the same instance must be returned.
        SocketFactory customFactory = Mockito.mock(SocketFactory.class);
        appender.setSocketFactory(customFactory);
        SocketFactory retrievedFactory = appender.getSocketFactory();
        assertSame("Custom socket factory should be returned unchanged", customFactory, retrievedFactory);
    }
}
