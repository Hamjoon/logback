package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Executor;

/**
 * Fixed test for {@link ConcurrentServerRunner#run()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>the class {@code ServerThreadFactory} does not exist in the current Logback version;</li>
 *   <li>{@code ConcurrentServerRunner} requires a {@code ServerListener} and an {@code Executor}
 *       in its constructor and declares an abstract {@code configureClient} method;</li>
 *   <li>{@code ServerListener} does not define an {@code onAccept(Socket)} method – the correct
 *       callback is {@code clientAccepted(T)}.</li>
 * </ul>
 *
 * <p>This version adapts the test to the real API:
 * <ul>
 *   <li>uses a mock {@code Executor} instead of a non‑existent thread‑factory;</li>
 *   <li>provides the required constructor arguments;</li>
 *   <li>overrides {@code configureClient(Socket)} to return a mock {@code Client};</li>
 *   <li>captures the {@code Runnable} submitted to the executor and runs it to verify that
 *       the listener is notified via {@code clientAccepted(T)};</li>
 *   <li>verifies that the server socket is closed in the {@code finally} block.</li>
 * </ul>
 */
public class ConcurrentServerRunner_run_5_STest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // Mocks
        // -----------------------------------------------------------------
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Executor mockExecutor = Mockito.mock(Executor.class);
        ServerListener<Client> mockListener = Mockito.mock(ServerListener.class);
        Client mockClient = Mockito.mock(Client.class);

        // -----------------------------------------------------------------
        // Behaviour of the mocked ServerSocket
        // -----------------------------------------------------------------
        // First call to accept() returns a socket, second call throws an
        // IOException to break the accept‑loop.
        Mockito.when(mockServerSocket.accept())
                .thenReturn(mockSocket)
                .thenThrow(new IOException("socket closed"));

        // -----------------------------------------------------------------
        // Runner under test – we inject the mocked ServerSocket and provide
        // a trivial implementation of configureClient().
        // -----------------------------------------------------------------
        ConcurrentServerRunner<Client> runner = new ConcurrentServerRunner<Client>(mockListener, mockExecutor) {
            @Override
            protected ServerSocket createServerSocket() throws IOException {
                return mockServerSocket;
            }

            @Override
            protected Client configureClient(Socket socket) throws IOException {
                // The socket is not used in this test – we simply return a mock client.
                return mockClient;
            }
        };

        // -----------------------------------------------------------------
        // Execute the runner. It will accept one socket, submit a task to the
        // executor and then exit because the second accept() throws.
        // -----------------------------------------------------------------
        runner.run();

        // -----------------------------------------------------------------
        // Verify that a task was submitted to the executor.
        // -----------------------------------------------------------------
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        Mockito.verify(mockExecutor).execute(runnableCaptor.capture());
        Runnable submittedTask = runnableCaptor.getValue();
        assert submittedTask != null : "A Runnable should have been submitted to the executor";

        // -----------------------------------------------------------------
        // Run the captured task – this should invoke the listener.
        // -----------------------------------------------------------------
        submittedTask.run();

        // -----------------------------------------------------------------
        // Verify that the listener was notified about the accepted client.
        // -----------------------------------------------------------------
        Mockito.verify(mockListener).clientAccepted(mockClient);

        // -----------------------------------------------------------------
        // Finally, ensure that the server socket was closed.
        // -----------------------------------------------------------------
        Mockito.verify(mockServerSocket).close();
    }
}
