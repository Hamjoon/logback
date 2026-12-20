package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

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
        Closeable client1 = Mockito.mock(Closeable.class);
        Closeable client2 = Mockito.mock(Closeable.class);
        List<Closeable> clients = Arrays.asList(client1, client2);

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
     * Minimal concrete implementation of {@link ConcurrentServerRunner} that
     * supplies a deterministic {@code accept} implementation for the test.
     */
    private static class TestRunner extends ConcurrentServerRunner<Closeable> {
        private final List<Closeable> clients;

        TestRunner(List<Closeable> clients) {
            this.clients = clients;
        }

        @Override
        protected void accept(ClientVisitor<Closeable> visitor) {
            // Simulate the server iterating over all currently connected clients.
            for (Closeable client : clients) {
                visitor.visit(client);
            }
        }

        // The original class may have other abstract members; they are not needed
        // for this test and can remain unimplemented if they are not abstract.
    }
}
