package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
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
     * that supplies the required abstract methods.  The protected
     * {@code createServerRunner} method is exposed via a public wrapper so
     * that the test can invoke it.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private static final long serialVersionUID = 1L;

        /**
         * The original abstract method in {@link AbstractServerSocketAppender}
         * is {@code public}.  The test implementation simply returns a
         * non‑null dummy value (or {@code null} if the concrete type is not
         * used by the code under test).  Returning {@code null} is safe because
         * the {@code createServerRunner} logic does not touch the encoder.
         */
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }

        /**
         * Supplies a client‑queue size.  The method in the base class is
         * {@code public}, therefore the overriding method must also be public.
         */
        @Override
        public int getClientQueueSize() {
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
