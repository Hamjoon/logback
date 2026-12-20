package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.Duration;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_start_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    QueueFactory queueFactory;

    @Mock
    ObjectWriterFactory objectWriterFactory;

    @Mock
    BlockingDeque<String> deque;

    @Mock
    Context context;

    @Mock
    ExecutorService executorService;

    @Mock
    Future<?> future;

    /* --------------------------------------------------------------------- */
    TestSocketAppender<String> appender;

    /* --------------------------------------------------------------------- */
    static class TestSocketAppender<E> extends AbstractSocketAppender<E> {

        // Captured data for assertions
        final List<String> errors = new ArrayList<>();

        final List<String> warnings = new ArrayList<>();

        SocketConnector createdConnector;

        InetAddress capturedAddress;

        int capturedPort;

        long capturedInitialDelay;

        long capturedRetryDelay;

        TestSocketAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory) {
            super(queueFactory, objectWriterFactory);
        }

        @Override
        protected PreSerializationTransformer<E> getPST() {
            // not needed for start() tests
            return null;
        }

        @Override
        protected void postProcessEvent(E event) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // Override the logging hooks so that we can assert on them later.
        // -----------------------------------------------------------------
        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        // -----------------------------------------------------------------
        // Capture the arguments used to create the connector.
        // The signature must match the one in AbstractSocketAppender exactly.
        // -----------------------------------------------------------------
        protected SocketConnector createConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            this.capturedAddress = address;
            this.capturedPort = port;
            this.capturedInitialDelay = initialDelay;
            this.capturedRetryDelay = retryDelay;
            this.createdConnector = mock(SocketConnector.class);
            return this.createdConnector;
        }

        // -----------------------------------------------------------------
        // Allow resetting the context to null (the original ContextAwareBase
        // implementation forbids this).  This is needed for the
        // start_whenContextIsNull_throwsNPE test.
        // -----------------------------------------------------------------
        @Override
        public void setContext(Context ctx) {
            if (ctx == null) {
                // Direct field access (protected in ContextAwareBase) to reset it.
                this.context = null;
            } else {
                super.setContext(ctx);
            }
        }

        // Simple getters for the captured logs
        List<String> getErrors() {
            return errors;
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stub the factories and executor used inside start()
//         when(queueFactory.newLinkedBlockingDeque(anyInt())).thenReturn(deque);
        when(context.getExecutorService()).thenReturn(executorService);
//         when(executorService.submit(any(Runnable.class))).thenReturn(future);
        // Create a concrete subclass (the abstract methods are no‑ops)
        appender = new TestSocketAppender<>(queueFactory, objectWriterFactory);
        appender.setContext(context);
        // a resolvable host for InetAddress.getByName
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(10);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks so that interactions from one test do not affect another
        reset(queueFactory, objectWriterFactory, deque, context, executorService, future);
    }

    /* --------------------------------------------------------------------- */
    private String getPeerId(AbstractSocketAppender<?> a) throws Exception {
        var f = AbstractSocketAppender.class.getDeclaredField("peerId");
        f.setAccessible(true);
        return (String) f.get(a);
    }

    @Test
    void start_whenConfigurationIsValid_startsAppender() {
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be started when configuration is valid");
        verify(queueFactory).newLinkedBlockingDeque(eq(10));
        verify(executorService).submit(any(Runnable.class));
    }

    @Test
    void start_whenPortIsZero_doesNotStartAppender() {
        // given
        // invalid port
        appender.setPort(0);
        // when
        appender.start();
        // then
        assertFalse(appender.isStarted(), "Appender must not start when port is invalid");
        verify(queueFactory, never()).newLinkedBlockingDeque(anyInt());
        verify(executorService, never()).submit(any(Runnable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenAlreadyStarted_returnsImmediately() {
        // first start – should succeed
        appender.start();
        assertTrue(appender.isStarted());
        // clear previous interactions to focus on the second call
        clearInvocations(queueFactory, executorService, future);
        // second start – early exit expected
        appender.start();
        // no additional interactions with collaborators
        verifyNoInteractions(queueFactory, executorService, future);
        // no new errors or warnings
        assertTrue(appender.getErrors().isEmpty());
        assertTrue(appender.getWarnings().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(ints = { 0, -1, -100 })
    void start_whenPortInvalid_logsErrorAndDoesNotStart(int invalidPort) {
        appender.setPort(invalidPort);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start with invalid port");
        assertTrue(appender.getErrors().stream().anyMatch(m -> m.contains("No port was configured")), "Expected port error message");
        verify(queueFactory, never()).newLinkedBlockingDeque(anyInt());
        verify(executorService, never()).submit(any(Runnable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenRemoteHostMissing_logsErrorAndDoesNotStart() {
        // make host null
        appender.setRemoteHost(null);
        appender.start();
        assertFalse(appender.isStarted());
        assertTrue(appender.getErrors().stream().anyMatch(m -> m.contains("No remote host was configured")), "Expected host error message");
        verify(queueFactory, never()).newLinkedBlockingDeque(anyInt());
        verify(executorService, never()).submit(any(Runnable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenQueueSizeZero_logsWarnButStarts() {
        // deprecated but allowed
        appender.setQueueSize(0);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start even with queueSize == 0");
        assertTrue(appender.getWarnings().stream().anyMatch(m -> m.contains("Queue size of zero is deprecated")), "Expected deprecation warning");
        // still creates a deque (the factory is called with 0)
        verify(queueFactory).newLinkedBlockingDeque(eq(0));
        verify(executorService).submit(any(Runnable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenQueueSizeNegative_logsErrorAndDoesNotStart() {
        appender.setQueueSize(-5);
        appender.start();
        assertFalse(appender.isStarted());
        assertTrue(appender.getErrors().stream().anyMatch(m -> m.contains("Queue size must be greater than zero")), "Expected queue size error");
        verify(queueFactory, never()).newLinkedBlockingDeque(anyInt());
        verify(executorService, never()).submit(any(Runnable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenHostCannotBeResolved_logsErrorAndDoesNotStart() {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(() -> InetAddress.getByName("localhost")).thenThrow(new UnknownHostException("mocked unknown host"));
            appender.start();
            assertFalse(appender.isStarted());
            assertTrue(appender.getErrors().stream().anyMatch(m -> m.contains("unknown host")), "Expected unknown host error");
            verify(queueFactory, never()).newLinkedBlockingDeque(anyInt());
            verify(executorService, never()).submit(any(Runnable.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenAllValid_createsResourcesAndStarts() throws Exception {
        // Use a real Duration (5 seconds) to also verify retryDelay later
        appender.setReconnectionDelay(new Duration(5000));
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // verify deque creation
        verify(queueFactory).newLinkedBlockingDeque(eq(10));
        // verify task submission
        verify(executorService).submit(any(Runnable.class));
        // verify peerId format
        String peerId = getPeerId(appender);
        assertEquals("remote peer localhost:1234: ", peerId);
        // verify connector creation parameters
        assertNotNull(appender.createdConnector, "Connector should have been created");
        assertEquals("localhost", appender.capturedAddress.getHostName());
        assertEquals(1234, appender.capturedPort);
        assertEquals(0L, appender.capturedInitialDelay);
        assertEquals(5000L, appender.capturedRetryDelay);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_withCustomReconnectionDelay_passesCorrectRetryDelay() {
        // PT10S == 10 seconds -> 10_000 ms
        appender.setReconnectionDelay(new Duration(10_000));
        appender.start();
        assertTrue(appender.isStarted());
        assertEquals(10_000L, appender.capturedRetryDelay, "Connector should receive retryDelay derived from reconnectionDelay");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenQueueFactoryIsNull_throwsNPE() throws Exception {
        // set the private field to null via reflection
        var f = AbstractSocketAppender.class.getDeclaredField("queueFactory");
        f.setAccessible(true);
        f.set(appender, null);
        assertThrows(NullPointerException.class, appender::start, "Expected NPE when queueFactory is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenContextIsNull_throwsNPE() {
        // context becomes null
        appender.setContext(null);
        assertThrows(NullPointerException.class, appender::start, "Expected NPE when context is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenExecutorRejects_throwsRejectedExecutionException() {
        when(executorService.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("rejected"));
        assertThrows(RejectedExecutionException.class, appender::start, "Exception from executor should propagate");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_whenReconnectionDelayIsNull_throwsNPE() throws Exception {
        var f = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        f.setAccessible(true);
        f.set(appender, null);
        assertThrows(NullPointerException.class, appender::start, "Expected NPE when reconnectionDelay is null");
    }
}