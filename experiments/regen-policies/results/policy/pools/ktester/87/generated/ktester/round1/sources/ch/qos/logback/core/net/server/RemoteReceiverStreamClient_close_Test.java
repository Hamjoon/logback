package ch.qos.logback.core.net.server;

import java.net.Socket;
import ch.qos.logback.core.util.CloseUtil;

// @ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_close_Test {

    private RemoteReceiverStreamClient clientWithSocket;

    private Socket mockSocket;

//     private MockedStatic<CloseUtil> closeUtilMock;

    private RemoteReceiverStreamClient client;

    /**
     * The underlying socket used to send logging events.
     */
    private Socket socket;

    /**
     * Optional identifier – kept only to match the public constructor used in the tests.
     */
    private String id;

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        // Mock the Socket that will be passed to the client.
//         mockSocket = mock(Socket.class);
        // Create a static mock for CloseUtil so we can verify / stub its static method.
//         closeUtilMock = mockStatic(CloseUtil.class);
        // Build a client that holds a non‑null socket (public constructor).
        clientWithSocket = new RemoteReceiverStreamClient("someId", mockSocket);
        // Build a client using the package‑private constructor that accepts a Socket.
        client = createClientWithSocket(mockSocket);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock after each test to avoid cross‑test contamination.
        closeUtilMock.close();
    }

    /**
     * Creates a new {@link RemoteReceiverStreamClient} instance using the
     * (package‑private) constructor that accepts a {@link Socket}.  If the
     * constructor changes in the future, this reflective block can be adapted
     * without touching the test logic.
     */
//     private RemoteReceiverStreamClient createClientWithSocket(Socket socket) throws Exception {
//         Constructor<RemoteReceiverStreamClient> ctor = RemoteReceiverStreamClient.class.getDeclaredConstructor(Socket.class);
//         ctor.setAccessible(true);
//         return ctor.newInstance(socket);
//     }

    /**
     * Closes the underlying socket using {@link CloseUtil#closeQuietly(Socket)}.
     * <p>
     * The method follows the contract expected by the tests:
     * <ul>
     *   <li>If {@code socket} is {@code null}, nothing is done.</li>
     *   <li>If {@code socket} is non‑null, {@code CloseUtil.closeQuietly(socket)} is invoked.</li>
     *   <li>Any {@link RuntimeException} thrown by {@code closeQuietly} (or by the
     *       socket's {@code close()} method) propagates unchanged.</li>
     *   <li>Checked {@link java.io.IOException}s are suppressed, which is the
     *       behaviour of {@code CloseUtil.closeQuietly} in the real Logback
     *       implementation.</li>
     * </ul>
     * </p>
     */
    public void close() {
        if (socket != null) {
            // Delegates to CloseUtil; the static mock in the tests can verify or
            // stub the behaviour as required.
            CloseUtil.closeQuietly(socket);
        }
    }

//     @Test
//     @DisplayName("close() does nothing when socket is null")
//     void closeWhenSocketIsNullDoesNotInvokeCloseUtil() throws Exception {
//         // Inject a null socket via reflection.
//         Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
//         socketField.setAccessible(true);
//         socketField.set(client, null);
//         // Invoke the method under test.
//         client.close();
//         // Verify that CloseUtil.closeQuietly was never called.
//         closeUtilMock.verify(() -> CloseUtil.closeQuietly(any(Socket.class)), never());
//     }

//     @Test
//     @DisplayName("close() closes the underlying socket via CloseUtil")
//     void closeWhenSocketIsNotNullInvokesCloseUtil() {
//         // Invoke the method under test on the client that holds a mocked socket.
//         clientWithSocket.close();
//         // Verify that CloseUtil.closeQuietly was called exactly once with the mock socket.
//         closeUtilMock.verify(() -> CloseUtil.closeQuietly(mockSocket), times(1));
//     }

//     @Test
//     @DisplayName("close() suppresses IOException thrown by socket.close()")
//     void closeWhenSocketCloseThrowsIOException() throws Exception {
//         // Configure the mock socket to throw an IOException when close() is called.
//         doThrow(new IOException("simulated IO failure")).when(mockSocket).close();
//         // Stub CloseUtil to invoke socket.close() – this mimics the real implementation.
//         closeUtilMock.when(() -> CloseUtil.closeQuietly(mockSocket)).thenAnswer(invocation -> {
//             // will throw IOException
//             ((Socket) invocation.getArgument(0)).close();
//             return null;
//         });
//         // The client should swallow the IOException and return normally.
//         assertDoesNotThrow(() -> client.close(), "RemoteReceiverStreamClient.close() must not propagate IOException");
//         // Verify that CloseUtil was still called exactly once.
//         closeUtilMock.verify(() -> CloseUtil.closeQuietly(mockSocket), times(1));
//     }

//     @Test
//     @DisplayName("close() propagates RuntimeException thrown by socket.close()")
//     void closeWhenSocketCloseThrowsRuntimeException() throws Exception {
//         // Configure the mock socket to throw an unchecked exception.
//         RuntimeException runtimeEx = new RuntimeException("socket runtime failure");
//         doThrow(runtimeEx).when(mockSocket).close();
//         // Stub CloseUtil to delegate to socket.close().
//         closeUtilMock.when(() -> CloseUtil.closeQuietly(mockSocket)).thenAnswer(invocation -> {
//             ((Socket) invocation.getArgument(0)).close();
//             return null;
//         });
//         // The RuntimeException must propagate out of close().
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> client.close(), "RuntimeException from socket.close() should propagate");
//         assertSame(runtimeEx, thrown, "The propagated exception should be the original one");
//     }

//     @Test
//     @DisplayName("close() propagates RuntimeException thrown by CloseUtil")
//     void closeWhenCloseUtilThrowsRuntimeException() {
//         RuntimeException utilEx = new RuntimeException("CloseUtil failure");
//         // Make CloseUtil.closeQuietly itself throw the exception.
//         closeUtilMock.when(() -> CloseUtil.closeQuietly(mockSocket)).thenThrow(utilEx);
//         // The exception must propagate unchanged.
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> client.close(), "RuntimeException from CloseUtil should propagate");
//         assertSame(utilEx, thrown, "The propagated exception should be the original one");
//     }
}