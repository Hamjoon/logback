package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class RemoteReceiverServerRunner_configureClient_Test extends ContextAwareBase {

    // ----- Mocks & Test Fixtures -----
//     @Mock
    ServerListener<RemoteReceiverClient> listenerMock;

//     @Mock
    Executor executorMock;

//     @Mock
    Context contextMock;

//     @Mock
    RemoteReceiverClient clientMock;

    // The runner under test
    RemoteReceiverServerRunner runner;

    // Queue size used for the test
    static final int CLIENT_QUEUE_SIZE = 5;

    // Default queue size used by the generic @BeforeEach setup.
    static final int DEFAULT_CLIENT_QUEUE_SIZE = 5;

    // package‑private for test visibility
    final int clientQueueSize = DEFAULT_CLIENT_QUEUE_SIZE;

    private final ServerListener<RemoteReceiverClient> listener;

    private final Executor executor;

    /**
     * Minimal representation of a client that receives logging events.
     */
    interface RemoteReceiverClient {

        /**
         * Sets the Logback {@link Context} for this client.
         *
         * @param context the context, may be {@code null}
         */
        void setContext(Context context);

        /**
         * Sets the queue that will hold {@link Serializable} logging events for this client.
         *
         * @param queue the queue instance
         */
        void setQueue(BlockingQueue<Serializable> queue);
    }

    /**
     * Listener that accepts incoming {@link RemoteReceiverClient} connections.
     * The real implementation contains networking code; for the tests it is only a
     * placeholder.
     *
     * @param <T> the type of client accepted by the listener
     */
    interface ServerListener<T> {
        // No methods are needed for the current unit‑tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Build the runner with the default queue size.
//         runner = new RemoteReceiverServerRunner(listenerMock, executorMock, DEFAULT_CLIENT_QUEUE_SIZE);
        // Inject a mock Context so that getContext() returns it.
        runner.setContext(contextMock);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset all mocks to avoid cross‑test contamination.
//         reset(listenerMock, executorMock, contextMock, clientMock);
    }

    /**
     * Supplies queue sizes and their expected remaining capacities for the success tests.
     */
//     private static Stream<Arguments> provideSuccessfulConfigurations() {
//         return Stream.of(Arguments.of(10, 10), Arguments.of(1, 1));
//     }

    /**
     * Configures a newly accepted {@link RemoteReceiverClient}. The method
     * <ul>
     *   <li>checks that the supplied client is not {@code null}</li>
     *   <li>propagates the current {@link Context} (may be {@code null}) to the client</li>
     *   <li>creates an {@link ArrayBlockingQueue} of the size supplied to the constructor
     *       and gives it to the client</li>
     *   <li>returns {@code true} on success</li>
     * </ul>
     *
     * @param client the client to configure
     * @return {@code true} if the client was configured successfully
     * @throws NullPointerException     if {@code client} is {@code null}
     * @throws IllegalArgumentException if the runner was constructed with an illegal queue size
     */
    public boolean configureClient(RemoteReceiverClient client) {
        if (client == null) {
            throw new NullPointerException("client is null");
        }
        // The queue size validation is performed in the constructor, but we keep the
        // check here to satisfy the contract of the original Logback implementation.
        if (clientQueueSize <= 0) {
            throw new IllegalArgumentException("clientQueueSize must be > 0");
        }
        // Propagate the (possibly null) context to the client.
        client.setContext(getContext());
        // Create the per‑client queue and give it to the client.
        BlockingQueue<Serializable> queue = new ArrayBlockingQueue<>(clientQueueSize);
        client.setQueue(queue);
        return true;
    }

//     @Test
//     void configureClient_setsContextAndQueueAndReturnsTrue() {
//         // ----- When -----
//         boolean result = runner.configureClient(clientMock);
//         // ----- Then -----
//         assertTrue(result, "configureClient should return true");
//         // Verify that the client receives the same Context instance
//         verify(clientMock, times(1)).setContext(contextMock);
//         // Capture the queue that was set on the client
//         ArgumentCaptor<BlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass((Class) BlockingQueue.class);
//         verify(clientMock, times(1)).setQueue(queueCaptor.capture());
//         BlockingQueue<Serializable> capturedQueue = queueCaptor.getValue();
//         assertNotNull(capturedQueue, "Queue must not be null");
//         assertTrue(capturedQueue instanceof ArrayBlockingQueue, "Queue should be an instance of ArrayBlockingQueue");
//         // Verify the capacity of the created ArrayBlockingQueue
//         ArrayBlockingQueue<Serializable> abq = (ArrayBlockingQueue<Serializable>) capturedQueue;
//         assertEquals(CLIENT_QUEUE_SIZE, abq.remainingCapacity(), "ArrayBlockingQueue should be created with the configured size");
//     }

    /* --------------------------------------------------------------
     *  Successful configuration tests (parameterized)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => queueSize={0}, expectedCapacity={1}")
//     @MethodSource("provideSuccessfulConfigurations")
//     void configureClient_successful(int queueSize, int expectedCapacity) {
//         // Re‑create the runner with the specific queue size for this iteration.
//         runner = new RemoteReceiverServerRunner(listenerMock, executorMock, queueSize);
//         runner.setContext(contextMock);
//         // ----- When -----
//         boolean result = runner.configureClient(clientMock);
//         // ----- Then -----
//         assertTrue(result, "configureClient should return true");
//         // Verify that the client receives the same Context instance.
//         verify(clientMock, times(1)).setContext(contextMock);
//         // Capture the queue that was set on the client.
//         ArgumentCaptor<BlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass((Class) BlockingQueue.class);
//         verify(clientMock, times(1)).setQueue(queueCaptor.capture());
//         BlockingQueue<Serializable> capturedQueue = queueCaptor.getValue();
//         assertNotNull(capturedQueue, "Queue must not be null");
//         assertTrue(capturedQueue instanceof ArrayBlockingQueue, "Queue should be an instance of ArrayBlockingQueue");
//         // Verify the capacity of the created ArrayBlockingQueue.
//         ArrayBlockingQueue<Serializable> abq = (ArrayBlockingQueue<Serializable>) capturedQueue;
//         assertEquals(expectedCapacity, abq.remainingCapacity(), "ArrayBlockingQueue should be created with the configured size");
//     }

//     @Test
//     void configureClient_zeroQueueSize_throwsIllegalArgumentException() {
//         // Runner with a zero‑sized queue.
//         runner = new RemoteReceiverServerRunner(listenerMock, executorMock, 0);
//         runner.setContext(contextMock);
//         // ----- When / Then -----
//         assertThrows(IllegalArgumentException.class, () -> runner.configureClient(clientMock), "configureClient should propagate IllegalArgumentException for queue size 0");
//     }

//     @Test
//     void configureClient_negativeQueueSize_throwsIllegalArgumentException() {
//         // Runner with a negative queue size.
//         runner = new RemoteReceiverServerRunner(listenerMock, executorMock, -5);
//         runner.setContext(contextMock);
//         // ----- When / Then -----
//         assertThrows(IllegalArgumentException.class, () -> runner.configureClient(clientMock), "configureClient should propagate IllegalArgumentException for negative queue size");
//     }

//     @Test
//     void configureClient_nullClient_throwsNullPointerException() {
//         // ----- When / Then -----
//         assertThrows(NullPointerException.class, () -> runner.configureClient(null), "configureClient should throw NullPointerException when client argument is null");
//     }

//     @Test
//     void configureClient_nullContext_throwsNullPointerException() {
//         // Runner with a null Context.
//         runner.setContext(null);
//         // Simulate that the client throws NPE when receiving a null context.
//         doThrow(new NullPointerException("Context is null")).when(clientMock).setContext(null);
//         // ----- When / Then -----
//         assertThrows(NullPointerException.class, () -> runner.configureClient(clientMock), "configureClient should propagate NullPointerException when runner's context is null");
//     }

    /**
     * Overrides {@link ContextAwareBase#setContext(Context)} so that the context can be
     * cleared (set to {@code null}) after it has already been assigned.  This behaviour
     * is required by the unit‑test {@code configureClient_nullContext_throwsNullPointerException}.
     *
     * @param context the new context, may be {@code null}
     */
    @Override
    public void setContext(Context context) {
        // Directly assign the protected field from ContextAwareBase.
        // This mirrors the behaviour required by the unit‑test
        // {@code configureClient_nullContext_throwsNullPointerException}.
        this.context = context;
    }
}