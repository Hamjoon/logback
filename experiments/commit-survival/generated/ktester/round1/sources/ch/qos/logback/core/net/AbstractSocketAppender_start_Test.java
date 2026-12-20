package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.net.InetAddress;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.Duration;
import java.net.UnknownHostException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_start_Test {

    // ----- Mocks & test fixtures ------------------------------------------------
    @Mock
    QueueFactory mockQueueFactory;

    @Mock
    ObjectWriterFactory mockObjectWriterFactory;

    @Mock
    Context mockContext;

    @Mock
    ExecutorService mockExecutor;

    @Mock
    Future<?> mockFuture;

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it. The {@code newConnector} method returns a mock – the real
     * connector logic is not exercised in {@code start()}.
     */
    static class TestAppender extends AbstractSocketAppender<String> {

        TestAppender(QueueFactory qf, ObjectWriterFactory owf) {
            super(qf, owf);
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for the test
        }

        @Override
        protected SocketConnector newConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            // Return a mock – the real connector logic is not exercised in start()
            return mock(SocketConnector.class);
        }
    }

    /**
     * Variant that throws a {@link RuntimeException} from {@code newConnector}.
     * Because {@code createConnector} delegates to {@code newConnector},
     * this forces the exception to propagate out of {@code start()}.
     */
    static class TestAppenderConnectorThrows extends TestAppender {

        TestAppenderConnectorThrows(QueueFactory qf, ObjectWriterFactory owf) {
            super(qf, owf);
        }

        @Override
        protected SocketConnector newConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            throw new RuntimeException("connector creation failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mocks before each test to avoid cross‑test interference
        Mockito.reset(mockQueueFactory, mockObjectWriterFactory, mockContext, mockExecutor, mockFuture);
    }

    // ----- Helper to create a fresh appender for each test --------------------
//     private TestAppender createAppender() {
//         TestAppender appender = spy(new TestAppender(mockQueueFactory, mockObjectWriterFactory));
//         appender.setContext(mockContext);
//         when(mockContext.getExecutorService()).thenReturn(mockExecutor);
//         // Explicit generic cast to satisfy Mockito's type inference
//         when(mockExecutor.submit(any(Runnable.class))).thenReturn(mockFuture);
//         return appender;
//     }

//     private TestAppenderConnectorThrows createAppenderThrowingConnector() {
//         TestAppenderConnectorThrows appender = spy(new TestAppenderConnectorThrows(mockQueueFactory, mockObjectWriterFactory));
//         appender.setContext(mockContext);
//         when(mockContext.getExecutorService()).thenReturn(mockExecutor);
//         when(mockExecutor.submit(any(Runnable.class))).thenReturn(mockFuture);
//         return appender;
//     }

    @Test
    void start_whenAllConfigurationIsValid_startsAppenderAndInitialisesFields() throws Exception {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        // positive size
        appender.setQueueSize(10);
        // QueueFactory must return a real deque so that later code can use it
        when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(new LinkedBlockingDeque<>());
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be marked as started");
        // address must have been resolved
        InetAddress address = getPrivateField(appender, "address");
        assertNotNull(address, "InetAddress should have been resolved");
        // deque must have been created
        BlockingDeque<String> deque = getPrivateField(appender, "deque");
        assertNotNull(deque, "Deque should have been created");
        // peerId should contain host and port
        String peerId = getPrivateField(appender, "peerId");
        assertTrue(peerId.contains("localhost"), "peerId should contain the configured host");
        assertTrue(peerId.contains("12345"), "peerId should contain the configured port");
        // a connector must have been created
        SocketConnector connector = getPrivateField(appender, "connector");
        assertNotNull(connector, "Connector should have been created");
        // task submission to the executor service must have happened
        verify(mockExecutor, times(1)).submit(any(Runnable.class));
    }

    @Test
    void start_whenRemoteHostIsMissing_addsErrorAndDoesNotStart() {
        // GIVEN
        TestAppender appender = createAppender();
        // missing host
        appender.setRemoteHost(null);
        appender.setPort(12345);
        appender.setQueueSize(10);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted(), "Appender must not start when host is missing");
        // verify that an error was logged (protected method addError)
        verify(appender, times(1)).addError(contains("No remote host"));
        // ensure no executor submission happened
        verifyNoInteractions(mockExecutor);
    }

    @Test
    void start_whenPortIsNonPositive_addsErrorAndDoesNotStart() {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        // illegal port
        appender.setPort(0);
        appender.setQueueSize(10);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted(), "Appender must not start when port is non‑positive");
        verify(appender, times(1)).addError(contains("No port"));
        verifyNoInteractions(mockExecutor);
    }

    @Test
    void start_whenQueueSizeIsZero_logsWarnButContinues() throws Exception {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        // deprecated size
        appender.setQueueSize(0);
        // QueueFactory should still be called with 0 (the code uses the value as‑is)
        when(mockQueueFactory.newLinkedBlockingDeque(eq(0))).thenReturn(new LinkedBlockingDeque<>());
        // WHEN
        appender.start();
        // THEN
        // start should succeed despite the warning
        assertTrue(appender.isStarted(), "Appender should start even when queue size is zero");
        verify(appender, times(1)).addWarn(contains("deprecated"));
    }

    @Test
    void start_whenQueueSizeIsNegative_addsErrorAndDoesNotStart() {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        // illegal size
        appender.setQueueSize(-5);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted(), "Appender must not start when queue size is negative");
        verify(appender, times(1)).addError(contains("Queue size must be greater than zero"));
        verifyNoInteractions(mockExecutor);
    }

    // Reflection helper ---------------------------------------------------------
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String name) throws Exception {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return (T) field.get(target);
    }

    @Test
    void start_whenAlreadyStarted_returnsImmediately() throws Exception {
        // GIVEN – first start succeeds
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(5);
        when(mockQueueFactory.newLinkedBlockingDeque(eq(5))).thenReturn(new LinkedBlockingDeque<>());
        appender.start();
        assertTrue(appender.isStarted());
        // capture state after first start
        InetAddress address1 = getPrivateField(appender, "address");
        BlockingDeque<String> deque1 = getPrivateField(appender, "deque");
        SocketConnector connector1 = getPrivateField(appender, "connector");
        Future<?> task1 = getPrivateField(appender, "task");
        // WHEN – call start again
        appender.start();
        // THEN – no additional validation, no side‑effects
        assertSame(address1, getPrivateField(appender, "address"));
        assertSame(deque1, getPrivateField(appender, "deque"));
        assertSame(connector1, getPrivateField(appender, "connector"));
        assertSame(task1, getPrivateField(appender, "task"));
        // no extra error/warn calls
        verify(appender, never()).addError(anyString());
        verify(appender, never()).addWarn(anyString());
        // executor submit should have been called only once
        verify(mockExecutor, times(1)).submit(any(Runnable.class));
    }

    @Test
    void start_whenMultipleValidationErrors_reportsBothAndDoesNotStart() {
        // GIVEN
        TestAppender appender = createAppender();
        // missing host
        appender.setRemoteHost(null);
        // illegal port
        appender.setPort(-1);
        appender.setQueueSize(10);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted());
        verify(appender, times(1)).addError(contains("No port"));
        verify(appender, times(1)).addError(contains("No remote host"));
        verifyNoInteractions(mockExecutor);
    }

    @Test
    void start_whenHostResolutionFails_addsErrorAndDoesNotStart() {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("non.existing.host.example");
        appender.setPort(1234);
        appender.setQueueSize(10);
        try (MockedStatic<InetAddress> mocked = mockStatic(InetAddress.class)) {
            mocked.when(() -> InetAddress.getByName("non.existing.host.example")).thenThrow(new UnknownHostException("unknown host"));
            // WHEN
            appender.start();
            // THEN
            assertFalse(appender.isStarted());
            verify(appender, times(1)).addError(contains("unknown host"));
            verifyNoInteractions(mockExecutor);
        }
    }

    @Test
    void start_whenReconnectionDelayIsZero_createsConnectorWithZeroRetryDelay() throws Exception {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(10);
        // zero delay
        appender.setReconnectionDelay(new Duration(0));
        when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(new LinkedBlockingDeque<>());
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted());
        // verify that createConnector (indirectly) received retryDelay = 0
        verify(appender, times(1)).newConnector(any(InetAddress.class), eq(1234), eq(0L), eq(0L));
    }

    @Test
    void start_whenReconnectionDelayIsNegative_passesNegativeValueToConnector() throws Exception {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(10);
        // negative
        appender.setReconnectionDelay(new Duration(-5000));
        when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(new LinkedBlockingDeque<>());
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted());
        verify(appender, times(1)).newConnector(any(InetAddress.class), eq(1234), eq(0L), eq(-5000L));
    }

    @Test
    void start_whenQueueSizeIsOne_startsWithoutWarning() throws Exception {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(1);
        when(mockQueueFactory.newLinkedBlockingDeque(eq(1))).thenReturn(new LinkedBlockingDeque<>());
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted());
        verify(appender, never()).addWarn(anyString());
        verify(appender, never()).addError(anyString());
        verify(mockQueueFactory, times(1)).newLinkedBlockingDeque(eq(1));
    }

    @Test
    void start_whenRemoteHostIsEmptyString_resolvesLoopbackAndStarts() throws Exception {
        // GIVEN
        TestAppender appender = createAppender();
        // empty string
        appender.setRemoteHost("");
        appender.setPort(1234);
        appender.setQueueSize(10);
        when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(new LinkedBlockingDeque<>());
        try (MockedStatic<InetAddress> mocked = mockStatic(InetAddress.class)) {
            // loopback
            InetAddress loopback = InetAddress.getByName(null);
            mocked.when(() -> InetAddress.getByName("")).thenReturn(loopback);
            // WHEN
            appender.start();
            // THEN
            assertTrue(appender.isStarted());
            InetAddress address = getPrivateField(appender, "address");
            assertEquals(loopback, address);
        }
    }

    @Test
    void start_whenQueueSizeZeroAndUnknownHost_logsBothMessagesAndDoesNotStart() {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("non.existing.host.example");
        appender.setPort(1234);
        appender.setQueueSize(0);
        try (MockedStatic<InetAddress> mocked = mockStatic(InetAddress.class)) {
            mocked.when(() -> InetAddress.getByName("non.existing.host.example")).thenThrow(new UnknownHostException("unknown host"));
            // WHEN
            appender.start();
            // THEN
            assertFalse(appender.isStarted());
            verify(appender, times(1)).addWarn(contains("deprecated"));
            verify(appender, times(1)).addError(contains("unknown host"));
            verifyNoInteractions(mockExecutor);
        }
    }

    @Test
    void start_whenPortIsMaxInt_startsSuccessfully() throws Exception {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(Integer.MAX_VALUE);
        appender.setQueueSize(10);
        when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(new LinkedBlockingDeque<>());
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted());
        String peerId = getPrivateField(appender, "peerId");
        assertTrue(peerId.contains(String.valueOf(Integer.MAX_VALUE)));
        verify(appender, never()).addError(anyString());
    }

    @Test
    void start_whenReconnectionDelayIsNull_throwsNullPointerException() {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(10);
        // explicit null
        appender.setReconnectionDelay(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, appender::start);
        assertFalse(appender.isStarted());
    }

    @Test
    void start_whenQueueFactoryIsNull_throwsNullPointerException() throws Exception {
        // GIVEN
        TestAppender appender = createAppender();
        // set queueFactory to null via reflection
        var field = AbstractSocketAppender.class.getDeclaredField("queueFactory");
        field.setAccessible(true);
        field.set(appender, null);
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(10);
        // WHEN / THEN
        assertThrows(NullPointerException.class, appender::start);
        assertFalse(appender.isStarted());
    }

    @Test
    void start_whenExecutorRejectsTask_throwsRejectedExecutionException() {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(10);
        when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(new LinkedBlockingDeque<>());
        when(mockExecutor.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("rejected"));
        // WHEN / THEN
        assertThrows(RejectedExecutionException.class, appender::start);
        assertFalse(appender.isStarted());
    }

    @Test
    void start_whenHostResolutionThrowsSecurityException_isHandledAsUnknownHost() {
        // GIVEN
        TestAppender appender = createAppender();
        appender.setRemoteHost("restricted.host");
        appender.setPort(1234);
        appender.setQueueSize(10);
        try (MockedStatic<InetAddress> mocked = mockStatic(InetAddress.class)) {
            mocked.when(() -> InetAddress.getByName("restricted.host")).thenThrow(new SecurityException("access denied"));
            // WHEN
            appender.start();
            // THEN
            assertFalse(appender.isStarted());
            verify(appender, times(1)).addError(contains("unknown host"));
        }
    }

    @Test
    void start_whenCreateConnectorThrowsRuntimeException_propagatesException() {
        // GIVEN
        TestAppenderConnectorThrows appender = createAppenderThrowingConnector();
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(10);
        when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(new LinkedBlockingDeque<>());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, appender::start);
        assertEquals("connector creation failed", ex.getMessage());
        assertFalse(appender.isStarted());
    }
}