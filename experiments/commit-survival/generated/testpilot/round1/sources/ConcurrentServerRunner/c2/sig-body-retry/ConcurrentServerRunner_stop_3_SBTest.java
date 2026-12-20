package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Tests the {@link ConcurrentServerRunner#stop()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The listener's {@code close()} method is invoked.</li>
 *   <li>All accepted client connections are closed.</li>
 * </ul>
 *
 * The test creates a concrete anonymous subclass of {@code ConcurrentServerRunner}
 * that supplies the required constructor arguments and implements the abstract
 * methods. A mocked client is added to the runner's internal client collection
 * via reflection so that {@code stop()} can close it.
 */
public class ConcurrentServerRunner_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create mocks for the listener and a client connection.
        // --------------------------------------------------------------------
        ServerListener mockListener = Mockito.mock(ServerListener.class);
        Client mockClient = Mockito.mock(Client.class);

        // --------------------------------------------------------------------
        // Create a concrete runner that satisfies the abstract contract.
        // --------------------------------------------------------------------
        Executor directExecutor = Runnable::run; // executes tasks in the calling thread
        ConcurrentServerRunner<Client> runner = new ConcurrentServerRunner<Client>(mockListener, directExecutor) {
            @Override
            protected void configureClient(Client client) {
                // No special configuration needed for the test.
            }

            @Override
            protected void accept(ClientVisitor<Client> visitor) {
                // Simulate a client being accepted.
                visitor.visit(mockClient);
            }
        };

        // --------------------------------------------------------------------
        // Inject the mocked client into the runner's internal client collection.
        // The field name in the original Logback source is "clients".
        // --------------------------------------------------------------------
        Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        List<Client> clientList = new ArrayList<>();
        clientList.add(mockClient);
        clientsField.set(runner, clientList);

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        runner.stop();

        // --------------------------------------------------------------------
        // Assert – verify that both the listener and the client were closed.
        // --------------------------------------------------------------------
        Mockito.verify(mockListener).close();
        Mockito.verify(mockClient).close();
    }
}
