package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for test
        }

        @Override
        protected void stopServer() {
            // no‑op for test
        }

        @Override
        protected void buildServerSocket() {
            // no‑op for test
        }

        /**
         * In newer Logback versions {@code AbstractServerSocketAppender} declares an
         * additional abstract method {@code getPST()}.  The concrete implementation
         * can simply return a dummy value because the test does not depend on it.
         */
        @Override
        protected int getPST() {
            return 0;
        }
    }

    /**
     * Retrieves the value of the private {@code clientQueueSize} field via reflection.
     */
    private static int getClientQueueSizeViaReflection(AbstractServerSocketAppender<?> appender)
            throws Exception {
        Field f = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        f.setAccessible(true);
        return (int) f.get(appender);
    }

    @Test
    public void testSetClientQueueSize() throws Exception {
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // Capture the default size (logback's default is 256, but we don't rely on the exact value)
        int defaultSize = getClientQueueSizeViaReflection(appender);

        // Set a new queue size
        int newSize = 1024;
        appender.setClientQueueSize(newSize);

        // Verify that the internal field reflects the new value
        int updatedSize = getClientQueueSizeViaReflection(appender);
        assertEquals("clientQueueSize should be updated to the value passed to setClientQueueSize",
                newSize, updatedSize);

        // Ensure the value actually changed from the default
        assertNotEquals("clientQueueSize should differ from the default after setting a new value",
                defaultSize, updatedSize);
    }
}
