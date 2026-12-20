package ch.qos.logback.core.net.server;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.net.Socket;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.util.CloseUtil;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_close_Test {

    /**
     * Mocked static wrapper for {@link CloseUtil}.
     */
    private static MockedStatic<CloseUtil> closeUtilMock;

    /**
     * Client instance that uses a real {@link Socket} (mocked).
     */
    private RemoteReceiverStreamClient clientWithSocket;

    /**
     * Client instance that uses an {@link OutputStream} (socket == null).
     */
    private RemoteReceiverStreamClient clientWithoutSocket;

    /**
     * Dummy output stream – required by the constructor that does not use a socket.
     */
    private final ByteArrayOutputStream dummyOutput = new ByteArrayOutputStream();

    @BeforeAll
    static void setupBeforeAll() {
        // Mock static methods of CloseUtil once for the whole test suite.
        closeUtilMock = Mockito.mockStatic(CloseUtil.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset interactions before each test to keep them independent.
        closeUtilMock.reset();
        // Prepare a mocked socket and a client that uses it.
        Socket mockSocket = Mockito.mock(Socket.class);
        clientWithSocket = new RemoteReceiverStreamClient("clientWithSocket", mockSocket);
        // Client created with an OutputStream → internal socket field is null.
        clientWithoutSocket = new RemoteReceiverStreamClient("clientWithoutSocket", dummyOutput);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static mock.
        closeUtilMock.close();
    }

    @Test
    void close_ShouldDoNothingWhenSocketIsNull() {
        // Act
        clientWithoutSocket.close();
        // Assert – the static mock must not have been interacted with.
        closeUtilMock.verifyNoInteractions();
    }

    @Test
    void close_ShouldCloseSocketWhenPresent()throws Exception {
        // Retrieve the private 'socket' field via reflection.
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Socket socket = (Socket) socketField.get(clientWithSocket);
        assertNotNull(socket, "Socket field should be non‑null for this test.");
        // Act
        clientWithSocket.close();
        // Verify that CloseUtil.closeQuietly was called exactly once with the same socket.
        closeUtilMock.verify(() -> CloseUtil.closeQuietly(socket), Mockito.times(1));
    }
}