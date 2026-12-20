package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

/**
 * Tests the {@code stop()} method of {@link ConcurrentServerRunner}.
 * The test verifies that the internal listener is closed and that any
 * connected client is also closed.
 */
public class ConcurrentServerRunner_stop_3_SBTest {

    /**
     * Minimal {@link Client} implementation that also implements {@link Closeable}
     * so that we can verify the {@code close()} call.
     */
    private static class DummyClient implements Client, Closeable {
        @Override
        public void close() {
            // no‑op – the mock will intercept this call
        }
    }

    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ServerSocket that the runner uses as its listener
        ServerSocket mockListener = Mockito.mock(ServerSocket.class);

        // mock a client that implements Closeable (the runner will call close() on it)
        DummyClient mockClient = Mockito.mock(DummyClient.class);

        // mock a ServerListener – the concrete implementation is not used because we
        // replace the internal ServerSocket via reflection
        ServerListener<DummyClient> mockServerListener = Mockito.mock(ServerListener.class);

        // use a direct executor to avoid thread‑creation overhead
        Executor directExecutor = Runnable::run;

        // create a concrete runner that injects the mocked listener and overrides
        // {@code accept} so we can control the client visitation.
        ConcurrentServerRunner<DummyClient> runner = new ConcurrentServerRunner<DummyClient>(mockServerListener,
                directExecutor) {

            @Override
            protected void configureClient(DummyClient client) {
                // no configuration needed for the test
            }

            @Override
            public void accept(ClientVisitor<DummyClient> visitor) {
                // simulate a single connected client
                visitor.visit(mockClient);
            }
        };

        // inject the mocked ServerSocket into the runner (the field is package‑private)
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // ----- act -----------------------------------------------------------
        runner.stop();

        // ----- assert ---------------------------------------------------------
        // verify that the listener was closed
        Mockito.verify(mockListener).close();

        // verify that the client was closed
        Mockito.verify(mockClient).close();
    }
}
