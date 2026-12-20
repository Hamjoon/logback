package ch.qos.logback.core.net.server;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.ServerListener;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerRunner_3_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code createServerRunner} method
     * and provides deterministic implementations for the abstract methods of
     * {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final int clientQueueSize;
        private final int port; // dummy value – required by the abstract API

        TestAppender(int clientQueueSize) {
            this.clientQueueSize = clientQueueSize;
            this.port = 0; // any non‑negative value is acceptable for the test
        }

        /** Required abstract method – make it {@code public} to match the superclass signature. */
        @Override
        public int getClientQueueSize() {
            return clientQueueSize;
        }

        /**
         * In the version of Logback used for the kata the abstract method is named
         * {@code getPST()}. It represents the port on which the server socket should
         * listen. For the purpose of this test a constant value is sufficient.
         */
        @Override
        public int getPST() {
            return port;
        }

        // Abstract methods from AppenderBase that are not relevant for this test.
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        // Expose the protected method for testing.
        @Override
        public ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                    Executor executor) {
            return super.createServerRunner(listener, executor);
        }
    }

    @Test
    public void testCreateServerRunner() throws Exception {
        // Arrange
        int expectedQueueSize = 13;
        TestAppender appender = new TestAppender(expectedQueueSize);

        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener = Mockito.mock(ServerListener.class);
        Executor executor = Mockito.mock(Executor.class);

        // Act
        ServerRunner<RemoteReceiverClient> runner = appender.createServerRunner(listener, executor);

        // Assert – basic contract
        assertNotNull("createServerRunner must not return null", runner);
        assertTrue("Returned runner should be a RemoteReceiverServerRunner",
                runner instanceof RemoteReceiverServerRunner);

        // Assert – internal state (client queue size)
        Field queueSizeField = runner.getClass().getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        int actualQueueSize = (int) queueSizeField.get(runner);
        assertEquals("Runner must be constructed with the appender's client queue size",
                expectedQueueSize, actualQueueSize);

        // Assert – executor is stored correctly
        Field executorField = runner.getClass().getDeclaredField("executor");
        executorField.setAccessible(true);
        Executor actualExecutor = (Executor) executorField.get(runner);
        assertSame("Runner must retain the supplied executor", executor, actualExecutor);
    }
}
