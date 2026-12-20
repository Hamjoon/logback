package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Socket;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.same;
import ch.qos.logback.core.util.CloseUtil;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_close_Test {

    private RemoteReceiverStreamClient clientWithSocket;

    private TestSocket testSocket;

    private RemoteReceiverStreamClient clientWithoutSocket;

    /**
     * A {@link Socket} subclass that records whether {@code close()} was called.
     */
    private static class TestSocket extends Socket {

        boolean closed = false;

        // optional exception for the swallow test
        IOException exceptionToThrow = null;

        @Override
        public void close() throws IOException {
            closed = true;
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            // Do NOT invoke super.close() – we do not have a real socket connection.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a client that holds a real socket (our TestSocket)
        testSocket = new TestSocket();
        clientWithSocket = new RemoteReceiverStreamClient("socketClient", testSocket);
        // initialise a client that holds a null socket (uses the OutputStream constructor)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        clientWithoutSocket = new RemoteReceiverStreamClient("streamClient", baos);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any resources are released – not strictly necessary for these simple tests.
        clientWithSocket = null;
        clientWithoutSocket = null;
        testSocket = null;
    }

    @Test
    void closeShouldQuietlyCloseNonNullSocket() {
        // When close() is invoked the TestSocket should have its close() method called.
        clientWithSocket.close();
        Assertions.assertTrue(testSocket.closed, "Socket.close() should have been invoked by RemoteReceiverStreamClient.close()");
    }

    @Test
    void closeShouldDoNothingWhenSocketIsNull() {
        // The client constructed with an OutputStream has a null socket.
        // Invoking close() must not throw any exception.
        Assertions.assertDoesNotThrow(() -> clientWithoutSocket.close(), "close() should not throw when the internal socket is null");
    }

    @Test
    void closeWhenSocketIsNullDoesNotInteractWithCloseUtil() {
        // Verify that CloseUtil.closeQuietly is never called when the socket field is null.
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            // socket is null
            clientWithoutSocket.close();
            mockedCloseUtil.verifyNoInteractions();
        }
    }

    @Test
    void closeCallsCloseUtilExactlyOnceForNonNullSocket()throws Exception {
        // Use a Mockito mock for Socket to verify that CloseUtil.closeQuietly receives it exactly once.
        Socket mockSocket = Mockito.mock(Socket.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("mockSocketClient", mockSocket);
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            // Let the static method delegate to the real implementation so that the mock socket's
            // close() is actually invoked (which does nothing by default).
            mockedCloseUtil.when(() -> CloseUtil.closeQuietly(same(mockSocket))).thenCallRealMethod();
            client.close();
            // Verify that CloseUtil.closeQuietly was called once with the exact mockSocket instance.
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(same(mockSocket)), Mockito.times(1));
        }
        // Additionally verify that the mock socket's close() method was called exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }

    @Test
    void closeSwallowsIOExceptionFromSocketClose()throws Exception {
        // Arrange a socket whose close() throws an IOException.
        Socket mockSocket = Mockito.mock(Socket.class);
        try {
            Mockito.doThrow(new IOException("simulated I/O error")).when(mockSocket).close();
        } catch (IOException e) {
            // This block will never be reached because doThrow does not execute the method.
        }
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("exceptionSocketClient", mockSocket);
        // Use the real CloseUtil.closeQuietly implementation to ensure the exception is swallowed.
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            mockedCloseUtil.when(() -> CloseUtil.closeQuietly(same(mockSocket))).thenCallRealMethod();
            // Act & Assert: close() must not propagate the IOException.
            Assertions.assertDoesNotThrow(client::close, "RemoteReceiverStreamClient.close() should swallow IOException from socket.close()");
        }
        // Verify that socket.close() was indeed attempted.
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}