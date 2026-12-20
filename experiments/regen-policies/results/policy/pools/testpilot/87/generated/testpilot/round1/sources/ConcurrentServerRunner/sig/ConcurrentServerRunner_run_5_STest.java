package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerListener;
import ch.qos.logback.core.net.server.ServerThreadFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_run_5_STest {

    @Test
    public void testRun() throws Exception {
        // ----- mocks ---------------------------------------------------------
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Thread mockThread = Mockito.mock(Thread.class);
        ServerThreadFactory mockThreadFactory = Mockito.mock(ServerThreadFactory.class);
        ServerListener mockListener = Mockito.mock(ServerListener.class);

        // ----- behaviour ------------------------------------------------------
        // first accept returns a socket, second accept throws an exception to break the loop
        Mockito.when(mockServerSocket.accept())
                .thenReturn(mockSocket)
                .thenThrow(new IOException("socket closed"));

        // thread factory returns a mocked thread that we can verify start() is called
        Mockito.when(mockThreadFactory.newThread(Mockito.any(Runnable.class)))
                .thenReturn(mockThread);

        // ----- runner ---------------------------------------------------------
        // subclass to inject our mocked ServerSocket via the protected factory method
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            @Override
            protected ServerSocket createServerSocket() throws IOException {
                return mockServerSocket;
            }
        };

        // inject the mocked thread factory and listener using reflection
        java.lang.reflect.Field tfField = ConcurrentServerRunner.class.getDeclaredField("threadFactory");
        tfField.setAccessible(true);
        tfField.set(runner, mockThreadFactory);

        java.lang.reflect.Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // ----- execution ------------------------------------------------------
        runner.run(); // runs until the second accept throws IOException

        // ----- verification ---------------------------------------------------
        // a thread should have been created for the accepted socket
        Mockito.verify(mockThreadFactory).newThread(Mockito.any(Runnable.class));
        // the created thread must have been started
        Mockito.verify(mockThread).start();
        // the listener must have been notified about the accepted socket
        Mockito.verify(mockListener).onAccept(mockSocket);
        // the server socket should have been closed in the finally block
        Mockito.verify(mockServerSocket).close();
    }
}
