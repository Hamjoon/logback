package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.net.server.ServerListener;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerRunner_3_STest {

    /**
     * Concrete subclass that makes the protected {@code createServerRunner} method
     * accessible for the test and provides a minimal implementation of the abstract
     * {@code createRemoteReceiverClient} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected RemoteReceiverClient createRemoteReceiverClient(java.net.Socket socket) {
            // Not needed for this test – return null.
            return null;
        }

        /**
         * Exposes the protected method so the test can invoke it.
         */
        ServerRunner<RemoteReceiverClient> exposeCreateServerRunner(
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
        AbstractServerSocketAppender.ServerRunner<RemoteReceiverClient> runner =
                appender.exposeCreateServerRunner(mockListener, mockExecutor);

        // Assert: the returned runner is not null and its internal fields reference the
        // same objects that were supplied.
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
