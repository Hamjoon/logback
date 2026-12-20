package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

/**
 * Fixed version of {@code ConcurrentServerRunner_stop_3_SBTest}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The generic type argument {@code Closeable} does not satisfy the bound {@code T extends Client}.</li>
 *   <li>{@code ConcurrentServerRunner} requires a {@code ServerListener<T>} and an {@code Executor}
 *       in its constructor.</li>
 *   <li>The abstract method {@code configureClient(T)} was not implemented.</li>
 *   <li>The overridden {@code accept} method had weaker visibility than the method declared in the
 *       super‑type.</li>
 * </ul>
 *
 * <p>This fixed test introduces a minimal {@code TestClient} that implements {@code Client}
 * (the required bound) and {@code Closeable}. It also supplies the required constructor
 * arguments (mocked {@code ServerListener} and {@code Executor}) and implements the missing
 * abstract method. The {@code accept} method is now {@code public} to match the visibility
 * of the method in the super‑type.
 */
public class ConcurrentServerRunner_stop_3_SBTest {

    /**
     * Verifies that {@link ConcurrentServerRunner#stop()} closes the server socket
     * and subsequently closes every client that has been accepted.
     */
    @Test
    public void testStop() throws Exception {
        // Mock the server socket that should be closed.
        ServerSocket listenerMock = Mockito.mock(ServerSocket.class);

        // Mock two client connections that should be closed.
        TestClient client1 = Mockito.mock(TestClient.class);
        TestClient client2 = Mockito.mock(TestClient.class);
        List<TestClient> clients = Arrays.asList(client1, client2);

        // Create a concrete runner that knows about the mocked clients.
        TestRunner runner = new TestRunner(clients);

        // Inject the mocked listener into the runner (the field is private in the
        // class under test, so we use reflection).
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, listenerMock);

        // Invoke the method under test.
        runner.stop();

        // Verify that the listener was closed.
        Mockito.verify(listenerMock).close();

        // Verify that each client was closed.
        Mockito.verify(client1).close();
        Mockito.verify(client2).close();
    }

    /**
     * Minimal client implementation that satisfies the generic bound
     * {@code T extends Client}. It also implements {@link Closeable} so that
     * the test can verify that {@code close()} is invoked.
     */
    private interface TestClient extends Client, Closeable {
        // No additional members required for the test.
    }

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner} that
     * supplies deterministic behaviour for the test.
     */
    private static class TestRunner extends ConcurrentServerRunner<TestClient> {

        private final List<TestClient> clients;

        TestRunner(List<TestClient> clients) {
            // The super‑class expects a ServerListener and an Executor.
            // For the purpose of this test we can pass mocks because the
            // listener field will be overwritten via reflection.
            super(Mockito.mock(ServerListener.class), Mockito.mock(Executor.class));
            this.clients = clients;
        }

        /**
         * The {@code accept} method is called by the runner's internal loop.
         * Here we simply visit every client that the test supplied.
         */
        @Override
        public void accept(ClientVisitor<TestClient> visitor) {
            for (TestClient client : clients) {
                visitor.visit(client);
            }
        }

        /**
         * No special configuration is required for the test client, so this
         * method is left empty.
         */
        @Override
        protected void configureClient(TestClient client) {
            // No‑op for the test.
        }
    }
}
