package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.net.server.ServerListener;
import ch.qos.logback.core.net.server.ServerRunner;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import org.junit.Test;
import java.util.concurrent.Executor;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;

/**
 * Tests the protected {@code createServerRunner} method of
 * {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_createServerRunner_3_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code createServerRunner}
     * method for testing.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<RemoteReceiverClient> {

        // -----------------------------------------------------------------
        // Abstract methods required by AbstractServerSocketAppender
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public String getRemoteHost() {
            return null; // not used in this test
        }

        @Override
        public int getPort() {
            return 0; // not used in this test
        }

        @Override
        public PatternLayoutEncoder getPST() {
            // not used in this test – return a stub
            return null;
        }

        /**
         * Public wrapper that simply forwards to the protected method in the
         * superclass.
         */
        public ServerRunner<RemoteReceiverClient> exposeCreateServerRunner(
                ServerListener<RemoteReceiverClient> listener,
                Executor executor) {
            return super.createServerRunner(listener, executor);
        }
    }

    @Test
    public void testCreateServerRunner() throws Exception {
        // Arrange ---------------------------------------------------------
        DummyAppender appender = new DummyAppender();
        int expectedQueueSize = 42;
        appender.setClientQueueSize(expectedQueueSize);

        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener =
                (ServerListener<RemoteReceiverClient>) Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        // Act -------------------------------------------------------------
        ServerRunner<RemoteReceiverClient> runner =
                appender.exposeCreateServerRunner(mockListener, mockExecutor);

        // Assert ----------------------------------------------------------
        assertNotNull("Runner must not be null", runner);
        // The concrete runner is a ServerRunner implementation; we cannot
        // reference the private inner class directly, so we check the simple
        // name instead.
        assertThat("Runner should be the expected inner class",
                runner.getClass().getSimpleName(),
                equalTo("RemoteReceiverServerRunner"));
        assertThat(runner, instanceOf(ServerRunner.class));

        // Verify that the internal fields have been wired correctly.
        // The inner class stores the listener, executor and clientQueueSize.
        Class<?> runnerClass = runner.getClass();

        Field listenerField = runnerClass.getDeclaredField("listener");
        listenerField.setAccessible(true);
        Object actualListener = listenerField.get(runner);
        assertSame("Listener should be the one supplied to createServerRunner",
                mockListener, actualListener);

        Field executorField = runnerClass.getDeclaredField("executor");
        executorField.setAccessible(true);
        Object actualExecutor = executorField.get(runner);
        assertSame("Executor should be the one supplied to createServerRunner",
                mockExecutor, actualExecutor);

        Field queueSizeField = runnerClass.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        int actualQueueSize = (int) queueSizeField.get(runner);
        assertEquals("clientQueueSize should match the value set on the appender",
                expectedQueueSize, actualQueueSize);
    }
}
