package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.ServerListener;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerRunner_3_SBTest {

    /**
     * Concrete subclass that simply exposes the protected {@code createServerRunner}
     * method and provides minimal implementations for the abstract members of
     * {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // expose the protected method for testing
        public ServerRunner<RemoteReceiverClient> createServerRunnerPublic(
                ServerListener<RemoteReceiverClient> listener,
                Executor executor) {
            return super.createServerRunner(listener, executor);
        }

        // -----------------------------------------------------------------
        // AbstractServerSocketAppender abstract members – minimal stubs
        // -----------------------------------------------------------------
        @Override
        public int getClientQueueSize() {
            // arbitrary non‑zero size used for verification
            return 5;
        }

        @Override
        public ServerSocket buildServerSocket() throws IOException {
            // Not used in this test – return null to satisfy the contract
            return null;
        }

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }

        // The missing abstract method in the original source
        @Override
        public PatternLayoutEncoder getPST() {
            // Not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testCreateServerRunner() throws Exception {
        // Arrange – create a test appender and mock collaborators
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener = Mockito.mock(ServerListener.class);
        Executor executor = Mockito.mock(Executor.class);

        // Act – invoke the method under test
        ServerRunner<RemoteReceiverClient> runner =
                appender.createServerRunnerPublic(listener, executor);

        // Assert – the runner must be a RemoteReceiverServerRunner
        assertNotNull(runner);
        assertTrue("Runner should be an instance of RemoteReceiverServerRunner",
                runner instanceof RemoteReceiverServerRunner);

        // Verify that the internal clientQueueSize matches the value returned by getClientQueueSize()
        Field queueSizeField = runner.getClass().getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        int actualQueueSize = (int) queueSizeField.get(runner);
        assertEquals("clientQueueSize should match the appender's configuration",
                5, actualQueueSize);
    }
}
