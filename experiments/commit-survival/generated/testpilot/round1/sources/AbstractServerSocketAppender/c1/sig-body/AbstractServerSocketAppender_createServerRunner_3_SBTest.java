package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.ServerListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractServerSocketAppender_createServerRunner_3_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that only supplies a client‑queue size.  The protected
     * {@code createServerRunner} method is exposed via a public wrapper so
     * that the test can invoke it.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private static final long serialVersionUID = 1L;

        @Override
        protected int getClientQueueSize() {
            // arbitrary non‑zero size used for verification
            return 7;
        }

        /**
         * Exposes the protected {@code createServerRunner} method for testing.
         */
        public ServerRunner<RemoteReceiverClient> exposeCreateServerRunner(
                ServerListener<RemoteReceiverClient> listener,
                Executor executor) {
            return super.createServerRunner(listener, executor);
        }
    }

    @Test
    public void testCreateServerRunner() throws Exception {
        // Arrange – mocks for the listener and executor
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener =
                (ServerListener<RemoteReceiverClient>) Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        TestAppender appender = new TestAppender();

        // Act – invoke the method under test
        ServerRunner<RemoteReceiverClient> runner =
                appender.exposeCreateServerRunner(mockListener, mockExecutor);

        // Assert – the runner must be a RemoteReceiverServerRunner
        assertNotNull(runner);
        assertThat(runner, instanceOf(RemoteReceiverServerRunner.class));

        // Use reflection to verify that the constructor arguments were stored
        Class<?> runnerClass = runner.getClass();

        // listener field
        Field listenerField = runnerClass.getDeclaredField("listener");
        listenerField.setAccessible(true);
        Object listenerValue = listenerField.get(runner);
        assertSame("listener should be the one supplied to createServerRunner",
                mockListener, listenerValue);

        // executor field
        Field executorField = runnerClass.getDeclaredField("executor");
        executorField.setAccessible(true);
        Object executorValue = executorField.get(runner);
        assertSame("executor should be the one supplied to createServerRunner",
                mockExecutor, executorValue);

        // clientQueueSize field
        Field sizeField = runnerClass.getDeclaredField("clientQueueSize");
        sizeField.setAccessible(true);
        int sizeValue = (int) sizeField.get(runner);
        assertEquals("clientQueueSize must match the value returned by getClientQueueSize()",
                7, sizeValue);
    }
}
