package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Create a runner instance
        ConcurrentServerRunner runner = new ConcurrentServerRunner();

        // Mock the ServerSocket that the runner will close
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        // Ensure close() does not throw
        Mockito.doNothing().when(mockSocket).close();

        // Mock a Thread that the runner will interrupt
        Thread mockThread = Mockito.mock(Thread.class);
        Mockito.doNothing().when(mockThread).interrupt();

        // Inject the mocks into the private fields of ConcurrentServerRunner
        Field socketField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(runner, mockSocket);

        Field threadField = ConcurrentServerRunner.class.getDeclaredField("thread");
        threadField.setAccessible(true);
        threadField.set(runner, mockThread);

        // Call stop() – this should close the socket and interrupt the thread
        runner.stop();

        // Verify that the ServerSocket was closed exactly once
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Verify that the thread was interrupted exactly once
        Mockito.verify(mockThread, Mockito.times(1)).interrupt();

        // After stop, the internal thread reference should be cleared (set to null)
        Object threadAfterStop = threadField.get(runner);
        assertNull("Thread reference should be cleared after stop()", threadAfterStop);
    }
}
