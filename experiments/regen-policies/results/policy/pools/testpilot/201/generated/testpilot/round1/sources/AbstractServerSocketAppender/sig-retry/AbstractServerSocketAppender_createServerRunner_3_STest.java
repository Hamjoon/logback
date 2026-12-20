package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

/**
 * Tests that {@link AbstractServerSocketAppender#createServerRunner(ServerListener, Executor)}
 * correctly stores the supplied listener and executor.
 *
 * The test uses a concrete subclass of {@link ServerSocketAppender} (which itself
 * extends {@link AbstractServerSocketAppender}) to expose the protected method.
 */
public class AbstractServerSocketAppender_createServerRunner_3_STest {

    /**
     * Concrete subclass that simply returns {@code null} for the remote‑receiver client
     * (the client is not needed for this test) and exposes the protected
     * {@code createServerRunner} method.
     */
    private static class TestAppender extends ServerSocketAppender {

        @Override
        protected RemoteReceiverClient createRemoteReceiverClient(java.net.Socket socket) {
            // Not required for this test.
            return null;
        }

        /**
         * Exposes the protected method so the test can invoke it.
         */
        AbstractServerSocketAppender.ServerRunner<RemoteReceiverClient> exposeCreateServerRunner(
                ServerListener<RemoteReceiverClient> listener,
                Executor executor) {
            return super.createServerRunner(listener, executor);
        }
    }

    @Test
    public void testCreateServerRunner() throws Exception {
        // Arrange: mocks for the listener and executor that will be passed to the method.
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener = Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        TestAppender appender = new TestAppender();

        // Act: invoke the protected method via the exposing wrapper.
        Object runner = appender.exposeCreateServerRunner(mockListener, mockExecutor);

        // Assert: the returned runner is not null.
        assertNotNull("ServerRunner should not be null", runner);

        // Use reflection because the fields are package‑private / private.
        Field listenerField = runner.getClass().getDeclaredField("listener");
        listenerField.setAccessible(true);
        Object actualListener = listenerField.get(runner);
        assertSame("Listener stored in ServerRunner must be the mock passed in",
                mockListener, actualListener);

        Field executorField = runner.getClass().getDeclaredField("executor");
        executorField.setAccessible(true);
        Object actualExecutor = executorField.get(runner);
        assertSame("Executor stored in ServerRunner must be the mock passed in",
                mockExecutor, actualExecutor);
    }
}
