package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.lang.reflect.Field;
import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setClientQueueSize_15_SBDTest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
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

            @Override
            protected void buildServerSocket() throws Exception {
                // no‑op
            }

            @Override
            protected void acceptConnection() throws Exception {
                // no‑op
            }

            @Override
            protected void closeServerSocket() {
                // no‑op
            }

            @Override
            protected void setServerSocketFactory(ServerSocketFactory serverSocketFactory) {
                // no‑op
            }

            @Override
            protected PreSerializationTransformer<Object> getPST() {
                return null;
            }
        };

        // Verify the default (implementation‑specific) value is not the test value.
        int testSize = 42;
        assertNotEquals(testSize, getClientQueueSize(appender));

        // Set the client queue size using the method under test.
        appender.setClientQueueSize(testSize);

        // Verify that the internal field was updated.
        assertEquals(testSize, getClientQueueSize(appender));
    }

    /**
     * Helper that uses reflection to read the protected {@code clientQueueSize}
     * field from {@link AbstractServerSocketAppender}.
     */
    private static int getClientQueueSize(AbstractServerSocketAppender<?> appender) throws Exception {
        Field f = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        f.setAccessible(true);
        return (int) f.get(appender);
    }
}
