package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_run_5_STest {

    @Test
    public void testRun() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock the low‑level socket infrastructure
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);

        // Mock a ServerRunner – it implements Runnable, therefore its
        // run() method has **no** arguments.
        ServerRunner mockServerRunner = mock(ServerRunner.class);
        CountDownLatch latch = new CountDownLatch(1);

        // When the runner’s run() method is invoked we count down the latch.
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(mockServerRunner).run();

        // First call to accept() returns a mock socket; the second call
        // blocks until the test thread is interrupted.
        when(mockServerSocket.accept())
                .thenReturn(mockSocket)               // first accept
                .thenAnswer(invocation -> {           // subsequent accepts block
                    while (!Thread.currentThread().isInterrupted()) {
                        Thread.sleep(10);
                    }
                    throw new IOException("Interrupted");
                });

        // ------------------------------------------------------------
        // Create a concrete ConcurrentServerRunner
        // ------------------------------------------------------------
        // ConcurrentServerRunner is abstract – it requires a concrete
        // implementation of the abstract createServerRunner(Socket) method.
        // We provide an anonymous subclass that simply returns the mocked
        // ServerRunner for every accepted socket.
        ConcurrentServerRunner runner = new ConcurrentServerRunner(mockServerSocket) {
            @Override
            protected ServerRunner createServerRunner(Socket socket) {
                // In a real implementation a new ServerRunner would be created
                // for each socket. For the test we reuse the mock.
                return mockServerRunner;
            }
        };

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        Thread t = new Thread(runner);
        t.start();

        // Wait until the mocked ServerRunner.run() has been called.
        boolean called = latch.await(2, TimeUnit.SECONDS);
        assertTrue("serverRunner.run should have been called", called);

        // Interrupt the thread to break out of the accept‑loop and wait for it.
        t.interrupt();
        t.join(2000);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that the mock ServerRunner was executed exactly once.
        verify(mockServerRunner, times(1)).run();

        // Verify that accept() was invoked at least once (the first call
        // returns the mock socket, the second call blocks until interruption).
        verify(mockServerSocket, atLeastOnce()).accept();
    }
}
