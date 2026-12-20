package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.ServerSocket;

/**
 * Fixed test for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 * <p>
 * The original test failed because {@link AbstractServerSocketAppender} has additional
 * abstract methods (e.g. {@code getPST()}) that were not implemented in the anonymous
 * subclass.  The test now provides minimal implementations for all abstract members,
 * allowing the class to be instantiated and the getter/setter to be exercised.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SDTest {

    @Test
    public void testGetClientQueueSize() {
        // Create a minimal concrete implementation of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op for test
            }

            @Override
            protected void stopServer() {
                // no‑op for test
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }

            /**
             * The abstract {@code getPST()} method (present in the Logback source) must be
             * implemented.  For the purpose of this unit test a {@code null} return value is
             * sufficient because the method is never invoked.
             */
            @Override
            protected ServerSocket getPST() {
                return null;
            }
        };

        // Verify that after setting a new value the getter reflects it.
        int newSize = 123;
        appender.setClientQueueSize(newSize);
        assertEquals("getClientQueueSize should return the value set via setClientQueueSize",
                     newSize, appender.getClientQueueSize());
    }
}
