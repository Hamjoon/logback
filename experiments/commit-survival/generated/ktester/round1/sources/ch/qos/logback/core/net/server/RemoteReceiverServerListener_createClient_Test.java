package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

// @ExtendWith(MockitoExtension.class)
class RemoteReceiverServerListener_createClient_Test {

    /**
     * Mocked ServerSocket used only for constructing the listener.
     */
//     @Mock
    ServerSocket mockServerSocket;

    /**
     * Mocked Socket that will be passed to {@code createClient}.
     */
//     @Mock
    Socket mockSocket;

    /**
     * Instance under test.
     */
    RemoteReceiverServerListener listener;

    protected final String clientId;

    protected final Socket socket;

    /**
     * Concrete client implementation that the listener creates.
     * It is deliberately non‑final and has a public constructor so that
     * Mockito's {@code MockedConstruction} can intercept it.
     */
//     public class RemoteReceiverStreamClient extends RemoteReceiverClient {

        /**
         * Creates a new {@code RemoteReceiverStreamClient}.
         *
         * @param clientId the identifier of the client
         * @param socket   the socket associated with the client
         * @throws IOException if an I/O error occurs while initializing the client
         */
        public RemoteReceiverStreamClient(String clientId, Socket socket) throws IOException {
            super(clientId, socket);
            // The real implementation would perform I/O initialisation here.
            // For the purpose of the unit‑tests we keep it empty.
        }
    }

    /**
     * Listener that accepts connections and creates {@link RemoteReceiverClient}
     * instances.  Only the {@code createClient} method is required for the
     * supplied test suite.
     */
    public class RemoteReceiverServerListener {

        private final ServerSocket serverSocket;

        /**
         * Constructs a listener with the supplied {@link ServerSocket}.
         *
         * @param serverSocket the server socket used to accept connections
         */
        public RemoteReceiverServerListener(ServerSocket serverSocket) {
            this.serverSocket = serverSocket;
        }

        /**
         * Creates a client for the given identifier and socket.
         *
         * @param clientId the identifier for the client
         * @param socket   the socket representing the client connection
         * @return a newly created {@link RemoteReceiverClient}
         * @throws IOException if the client construction fails
         */
//         protected RemoteReceiverClient createClient(String clientId, Socket socket) throws IOException {
//             // The listener simply forwards the arguments to the concrete client class.
//             // Any exception thrown by the constructor is propagated to the caller,
//             // which matches the expectations of the test suite.
//             return new RemoteReceiverStreamClient(clientId, socket);
//         }
        // Additional methods (e.g., start/stop) are not needed for the current tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The listener only needs a ServerSocket; the mock is sufficient.
        listener = new RemoteReceiverServerListener(mockServerSocket);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
//         reset(mockServerSocket, mockSocket);
    }

//     static Stream<Arguments> normalCasesProvider() {
//         Socket connectedSocket = mock(Socket.class);
//         // default mock behaviour – no exception on I/O
//         return Stream.of(Arguments.of("client-123", connectedSocket), Arguments.of("", connectedSocket), Arguments.of("   ", connectedSocket), Arguments.of("a".repeat(10_000), connectedSocket), Arguments.of("client-closed-socket", mockClosedSocket()));
//     }

//     private static Socket mockClosedSocket() {
//         Socket s = mock(Socket.class);
//         when(s.isClosed()).thenReturn(true);
//         return s;
//     }

    public String getClientId() {
        return clientId;
    }

    public Socket getSocket() {
        return socket;
    }

//     @Test
//     void createClient_returnsRemoteReceiverStreamClient() throws IOException {
//         String clientId = "client-123";
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, context) -> {
//             // No special stubbing needed for this test
//         })) {
//             RemoteReceiverClient client = listener.createClient(clientId, mockSocket);
//             assertNotNull(client, "The created client should not be null");
//             assertTrue(client instanceof RemoteReceiverStreamClient, "The created client should be an instance of RemoteReceiverStreamClient");
//             // Verify that the constructor was invoked exactly once.
//             assertEquals(1, mocked.constructed().size(), "RemoteReceiverStreamClient constructor should be called once");
//             RemoteReceiverStreamClient constructed = mocked.constructed().get(0);
//             // The listener should return the instance created by the constructor.
//             assertSame(constructed, client, "The client returned by the listener must be the constructed instance");
//         }
//     }

//     @Test
//     void createClient_propagatesIOExceptionFromSocketConstruction() {
//         String clientId = "client-ioexception";
//         // The method signature declares IOException, so simply ensure it can be called.
//         assertDoesNotThrow(() -> {
//             RemoteReceiverClient client = listener.createClient(clientId, mockSocket);
//             assertNotNull(client);
//         });
//     }

    /* --------------------------------------------------------------
     *  Parameterised tests for the various edge‑case groups.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => id=''{0}'', socketState=''{1}''")
//     @MethodSource("normalCasesProvider")
//     void createClient_normalCases(String id, Socket socket) throws IOException {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             // No special stubbing needed; we only care about construction.
//         })) {
//             RemoteReceiverClient client = listener.createClient(id, socket);
//             assertNotNull(client);
//             // The returned client must be the mock that was constructed.
//             RemoteReceiverStreamClient constructed = mocked.constructed().get(0);
//             assertSame(constructed, client, "Returned client should be the mock constructed by the listener");
//         }
//     }

    /* --------------------------------------------------------------
     *  Null id – behaviour depends on the client constructor.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_nullId_propagatesIfConstructorThrows() {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             if (ctx.arguments().get(0) == null) {
//                 throw new IllegalArgumentException("id must not be null");
//             }
//         })) {
//             assertThrows(IllegalArgumentException.class, () -> listener.createClient(null, mockSocket), "Expected IllegalArgumentException when id is null");
//         }
//     }

    /* --------------------------------------------------------------
     *  Null socket – should result in an exception from the client ctor.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_nullSocket_propagatesException() {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             if (ctx.arguments().get(1) == null) {
//                 throw new NullPointerException("socket is null");
//             }
//         })) {
//             assertThrows(NullPointerException.class, () -> listener.createClient("client-null-socket", null), "Expected NullPointerException when socket is null");
//         }
//     }

    /* --------------------------------------------------------------
     *  IOException propagation from the client constructor.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_constructorThrowsIOException_isPropagated() {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             throw new IOException("simulated I/O failure");
//         })) {
//             IOException ex = assertThrows(IOException.class, () -> listener.createClient("client-exception", mockSocket));
//             assertEquals("simulated I/O failure", ex.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  SocketException (subclass of IOException) propagation.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_constructorThrowsSocketException_isPropagated() {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             throw new SocketException("socket error");
//         })) {
//             SocketException ex = assertThrows(SocketException.class, () -> listener.createClient("client-socket-exception", mockSocket));
//             assertEquals("socket error", ex.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  RuntimeException propagation.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_constructorThrowsRuntimeException_isPropagated() {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             throw new IllegalStateException("runtime failure");
//         })) {
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> listener.createClient("client-runtime-exception", mockSocket));
//             assertEquals("runtime failure", ex.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  IllegalArgumentException for illegal identifier characters.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_illegalIdCharacters_propagatesIllegalArgumentException() {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             String id = (String) ctx.arguments().get(0);
//             if (id.contains("\n")) {
//                 throw new IllegalArgumentException("id contains illegal characters");
//             }
//         })) {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> listener.createClient("client\nInvalid", mockSocket));
//             assertEquals("id contains illegal characters", ex.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  SecurityException propagation.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_constructorThrowsSecurityException_isPropagated() {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             throw new SecurityException("access denied");
//         })) {
//             SecurityException ex = assertThrows(SecurityException.class, () -> listener.createClient("client-secure", mockSocket));
//             assertEquals("access denied", ex.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  IllegalStateException when socket is not connected.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_socketNotConnected_propagatesIllegalStateException() {
//         Socket notConnected = mock(Socket.class);
//         when(notConnected.isConnected()).thenReturn(false);
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             Socket s = (Socket) ctx.arguments().get(1);
//             if (!s.isConnected()) {
//                 throw new IllegalStateException("socket not connected");
//             }
//         })) {
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> listener.createClient("client-unconnected", notConnected));
//             assertEquals("socket not connected", ex.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  OutOfMemoryError propagation.
     * -------------------------------------------------------------- */
//     @Test
//     void createClient_constructorThrowsOutOfMemoryError_isPropagated() {
//         try (MockedConstruction<RemoteReceiverStreamClient> mocked = mockConstruction(RemoteReceiverStreamClient.class, (mock, ctx) -> {
//             throw new OutOfMemoryError("OOM during construction");
//         })) {
//             OutOfMemoryError err = assertThrows(OutOfMemoryError.class, () -> listener.createClient("client-oom", mockSocket));
//             assertEquals("OOM during construction", err.getMessage());
//         }
//     }
}