package ch.qos.logback.core.net.server;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the protected {@code getBacklog}/{@code setBacklog}
     * methods.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocket buildServerSocket() throws IOException {
            // No real server socket is needed for this test.
            return null;
        }

        @Override
        protected void postProcess(Socket socket) {
            // No post‑processing required for the test.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // A trivial transformer that returns the event unchanged.
            return new PreSerializationTransformer<Object>() {
                @Override
                public Object transform(Object event) {
                    return event;
                }
            };
        }
    }

    @Test
    public void testGetBacklog() {
        TestAppender appender = new TestAppender();

        // By default the backlog should be 0 (the value assigned in the base class).
        assertEquals("Default backlog should be 0", 0, appender.getBacklog());

        // Change the backlog and verify that the getter returns the new value.
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);
        assertEquals("Backlog after setBacklog should match the value provided",
                     expectedBacklog, appender.getBacklog());
    }
}
