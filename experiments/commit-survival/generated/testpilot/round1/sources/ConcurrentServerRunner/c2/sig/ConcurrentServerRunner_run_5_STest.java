package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_run_5_STest {

    @Test
    public void testRun() throws Exception {
        // Arrange
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        ServerRunner mockServerRunner = mock(ServerRunner.class);
        CountDownLatch latch = new CountDownLatch(1);

        // When the runner calls serverRunner.run(socket) we count down the latch
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(mockServerRunner).run(any(Socket.class));

        // First call to accept() returns a mock socket, subsequent calls block.
        // We make the second call block indefinitely; the test will interrupt the thread.
        when(mockServerSocket.accept()).thenReturn(mockSocket).thenAnswer(invocation -> {
            // block until the thread is interrupted
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(10);
            }
            throw new IOException("Interrupted");
        });

        // Create the runner with the mocked dependencies
        ConcurrentServerRunner runner = new ConcurrentServerRunner(mockServerSocket, mockServerRunner);

        // Act
        Thread t = new Thread(runner);
        t.start();

        // Wait until the serverRunner.run(socket) has been invoked
        boolean called = latch.await(2, TimeUnit.SECONDS);
        assertTrue("serverRunner.run should have been called", called);

        // Interrupt the thread to stop the loop and wait for it to finish
        t.interrupt();
        t.join(2000);

        // Assert
        verify(mockServerRunner, times(1)).run(mockSocket);
        verify(mockServerSocket, atLeastOnce()).accept();
    }
}
