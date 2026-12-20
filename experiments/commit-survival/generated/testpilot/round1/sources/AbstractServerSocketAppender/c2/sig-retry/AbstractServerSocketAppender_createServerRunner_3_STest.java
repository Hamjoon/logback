package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the protected {@code createServerRunner} method of
 * {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_createServerRunner_3_STest {

    /**
     * Concrete subclass that exposes the protected {@code createServerRunner}
     * method for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // Minimal implementations of the abstract members.
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        // Abstract method required by AbstractServerSocketAppender.
        @Override
        protected PatternLayoutEncoder getPST() {
            // not needed for this test
            return null;
        }

        /**
         * Public wrapper that delegates to the protected method in the super‑class.
         */
        public ServerRunner<RemoteReceiverClient> exposeCreateServerRunner(
                ServerListener<RemoteReceiverClient> listener,
                Executor executor) {
            return super.createServerRunner(listener, executor);
        }
    }

    @Test
    public void testCreateServerRunner() throws Exception {
        // Arrange: mock the collaborators required by the method.
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener =
                (ServerListener<RemoteReceiverClient>) Mockito.mock(ServerListener.class);
        Executor executor = Mockito.mock(Executor.class);

        TestAppender appender = new TestAppender();

        // Act: invoke the method under test.
        Object runner = appender.exposeCreateServerRunner(listener, executor);

        // Assert: the runner is non‑null.
        assertNotNull("createServerRunner should not return null", runner);

        // Find the inner class named ServerRunner via reflection.
        Class<?> serverRunnerClass = null;
        for (Class<?> inner : AbstractServerSocketAppender.class.getDeclaredClasses()) {
            if ("ServerRunner".equals(inner.getSimpleName())) {
                serverRunnerClass = inner;
                break;
            }
        }
        assertNotNull("ServerRunner inner class should be present", serverRunnerClass);

        // Verify the returned object is an instance of that inner class.
        assertThat(runner, instanceOf(serverRunnerClass));

        // Use reflection to verify that the internal fields were correctly set.
        Field listenerField = runner.getClass().getDeclaredField("listener");
        listenerField.setAccessible(true);
        Object actualListener = listenerField.get(runner);
        assertSame("Listener field should be the same instance passed in", listener, actualListener);

        Field executorField = runner.getClass().getDeclaredField("executor");
        executorField.setAccessible(true);
        Object actualExecutor = executorField.get(runner);
        assertSame("Executor field should be the same instance passed in", executor, actualExecutor);
    }
}
