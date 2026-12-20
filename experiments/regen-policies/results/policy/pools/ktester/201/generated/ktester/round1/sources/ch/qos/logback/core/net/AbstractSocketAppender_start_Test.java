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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.net.UnknownHostException;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_start_Test {

    @Mock
    QueueFactory // injected into the appender
    mockQueueFactory;

    @Mock
    ObjectWriterFactory // injected but not used in start()
    mockObjectWriterFactory;

    @Mock
    Context // Logback context
    mockContext;

    @Mock
    ExecutorService // supplied by the context
    mockExecutor;

    @Mock
    Future<?> // result of executor.submit(...)
    mockFuture;

    @Mock
    SocketConnector // connector created by the appender
    mockConnector;

    // concrete subclass under test
    TestSocketAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for the unit tests.  The generic type is {@code String}
     * because the tests do not depend on the actual event type.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        // expose fields for the test code (populated after start)
        public BlockingDeque<String> deque;

        public String peerId;

        public Future<?> task;

        TestSocketAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory) {
            super(queueFactory, objectWriterFactory);
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for the start() tests.
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the tests.
        }

        /**
         * After the superclass start() has populated its private fields we
         * copy them into the public fields so the test code can access them.
         */
        @Override
        public void start() {
            super.start();
            // copy private fields via reflection
            this.deque = (BlockingDeque<String>) getField(this, "deque");
            this.peerId = (String) getField(this, "peerId");
            this.task = (Future<?>) getField(this, "task");
        }

        /**
         * Simple reflection helper (mirrors the one in the outer test class).
         */
        private static Object getField(Object target, String name) {
            try {
                var f = target.getClass().getSuperclass().getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Override {@code setContext} so that tests can reset the context
         * (required for the {@code start_whenContextIsNull_throwsNPE} test).
         */
        @Override
        public void setContext(Context context) {
            try {
                var f = ContextAwareBase.class.getDeclaredField("context");
                f.setAccessible(true);
                f.set(this, context);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract class, injecting the
        // mocked factories.
        appender = Mockito.spy(new TestSocketAppender(mockQueueFactory, mockObjectWriterFactory));
        // Wire the mocked context and executor service.  The stubbings are
        // declared as lenient because many test cases abort before they are
        // exercised.
        lenient().when(mockContext.getExecutorService()).thenReturn(mockExecutor);
//         lenient().when(mockExecutor.submit(any(Runnable.class))).thenReturn(mockFuture);
        // The default context is required for the majority of tests.
        appender.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    /**
     * Reflectively set a private field value.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            var f = target.getClass().getSuperclass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void start_whenAllPropertiesSet_startsSuccessfully() throws Exception {
        // GIVEN – a fully configured appender
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(10);
        // the queue factory must return a real deque (the appender does not
        // inspect the concrete type)
        BlockingDeque<String> realDeque = new LinkedBlockingDeque<>();
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(realDeque);
        // Stub the protected newConnector() method so that no real socket work is performed.
        doReturn(mockConnector).when(appender).newConnector(any(InetAddress.class), eq(12345), anyLong(), anyLong());
        // WHEN – start() is invoked
        appender.start();
        // THEN – the appender is started and internal state is correct
        assertTrue(appender.isStarted(), "Appender should be started");
        assertNotNull(appender.deque, "Deque must be created");
        assertEquals(realDeque, appender.deque, "Deque instance must be the one from the factory");
        assertNotNull(appender.task, "Task submitted to the executor must be stored");
        assertEquals("remote peer localhost:12345: ", appender.peerId, "peerId must reflect host and port");
        // Verify interactions
        verify(mockQueueFactory).newLinkedBlockingDeque(eq(10));
        verify(mockExecutor).submit(any(Runnable.class));
        verify(appender).newConnector(any(InetAddress.class), eq(12345), anyLong(), anyLong());
    }

    @Test
    void start_whenPortIsZero_addsErrorAndDoesNotStart() {
        // GIVEN – missing port
        appender.setRemoteHost("localhost");
        // illegal value
        appender.setPort(0);
        appender.setQueueSize(10);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted(), "Appender must not start with an illegal port");
        verify(appender).addError(contains("No port was configured"));
        verifyNoMoreInteractions(mockQueueFactory, mockExecutor);
    }

    @Test
    void start_whenRemoteHostIsNull_addsErrorAndDoesNotStart() {
        // GIVEN – missing remote host
        appender.setRemoteHost(null);
        appender.setPort(1234);
        appender.setQueueSize(10);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted(), "Appender must not start without a remote host");
        verify(appender).addError(contains("No remote host was configured"));
        verifyNoMoreInteractions(mockQueueFactory, mockExecutor);
    }

    @Test
    void start_whenQueueSizeIsNegative_addsErrorAndDoesNotStart() {
        // GIVEN – invalid queue size
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(-5);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted(), "Appender must not start with a negative queue size");
        verify(appender).addError(contains("Queue size must be greater than zero"));
        verifyNoMoreInteractions(mockQueueFactory, mockExecutor);
    }

    /**
     * Reflectively obtain a private field value.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) {
        try {
            var f = target.getClass().getSuperclass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void start_whenAlreadyStarted_returnsImmediately() {
        // GIVEN – appender already started
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(10);
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(anyInt())).thenReturn(new LinkedBlockingDeque<>());
        doReturn(mockConnector).when(appender).newConnector(any(), anyInt(), anyLong(), anyLong());
        // first start – should succeed
        appender.start();
        assertTrue(appender.isStarted());
        // Reset interactions to capture only the second call
        clearInvocations(appender, mockQueueFactory, mockExecutor, mockConnector);
        // WHEN – start() invoked again
        appender.start();
        // THEN – nothing happens, super.start() not called again
        verify(appender, never()).addError(anyString());
        verify(appender, never()).addWarn(anyString());
        verify(mockQueueFactory, never()).newLinkedBlockingDeque(anyInt());
        verify(mockExecutor, never()).submit(any(Runnable.class));
        // The started flag stays true
        assertTrue(appender.isStarted());
    }

    @ParameterizedTest
    @CsvSource({ "-1, true", "0, true" })
    void start_whenPortInvalid_addsErrorAndDoesNotStart(int port, boolean expectError) {
        appender.setRemoteHost("localhost");
        appender.setPort(port);
        appender.setQueueSize(10);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start with invalid port");
        verify(appender).addError(contains("No port was configured"));
        verifyNoMoreInteractions(mockQueueFactory, mockExecutor);
    }

    @Test
    void start_whenRemoteHostIsEmpty_addsErrorAndDoesNotStart() {
        // Empty string leads to UnknownHostException
        appender.setRemoteHost("");
        appender.setPort(4560);
        appender.setQueueSize(10);
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(() -> InetAddress.getByName("")).thenThrow(new UnknownHostException());
            appender.start();
            assertFalse(appender.isStarted());
            verify(appender).addError(contains("unknown host"));
            verifyNoMoreInteractions(mockQueueFactory, mockExecutor);
        }
    }

    @Test
    void start_whenQueueSizeZero_addsWarnButContinues() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(0);
        // QueueFactory must still be called (size 0 is accepted)
        BlockingDeque<String> realDeque = new LinkedBlockingDeque<>();
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(eq(0))).thenReturn(realDeque);
        doReturn(mockConnector).when(appender).newConnector(any(), anyInt(), anyLong(), anyLong());
        appender.start();
        assertTrue(appender.isStarted());
        verify(appender).addWarn(contains("deprecated"));
        assertNotNull(getField(appender, "deque"));
    }

    @Test
    void start_whenQueueSizeNegative_addsErrorAndDoesNotStart() {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(-5);
        appender.start();
        assertFalse(appender.isStarted());
        verify(appender).addError(contains("Queue size must be greater than zero"));
        verifyNoMoreInteractions(mockQueueFactory, mockExecutor);
    }

    @Test
    void start_whenHostCannotBeResolved_addsErrorAndAborts() {
        appender.setRemoteHost("non.existent.host.example");
        appender.setPort(4560);
        appender.setQueueSize(10);
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(() -> InetAddress.getByName("non.existent.host.example")).thenThrow(new UnknownHostException());
            appender.start();
            assertFalse(appender.isStarted());
            verify(appender).addError(contains("unknown host"));
            verifyNoMoreInteractions(mockQueueFactory, mockExecutor);
        }
    }

    @ParameterizedTest
    @CsvSource({ // port, remoteHost, queueSize, reconnectionDelayMs, description
    "4560, localhost, 10, 30000, default values", "65535, localhost, 10, 30000, max port", "4560, localhost, 1, 30000, minimum positive queue", "4560, ::1, 10, 30000, IPv6 literal" })
    void start_whenConfigurationValid_startsSuccessfully(int port, String host, int qSize, long reconDelayMs, String _desc) throws Exception {
        appender.setRemoteHost(host);
        appender.setPort(port);
        appender.setQueueSize(qSize);
        appender.setReconnectionDelay(new Duration(reconDelayMs));
        BlockingDeque<String> realDeque = new LinkedBlockingDeque<>();
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(eq(qSize))).thenReturn(realDeque);
        doReturn(mockConnector).when(appender).newConnector(any(InetAddress.class), eq(port), anyLong(), eq(reconDelayMs));
        // Resolve the host (real InetAddress is fine for localhost / ::1)
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        assertSame(realDeque, getField(appender, "deque"));
        assertEquals("remote peer " + host + ":" + port + ": ", getField(appender, "peerId"));
        assertNotNull(getField(appender, "task"));
        verify(mockQueueFactory).newLinkedBlockingDeque(eq(qSize));
        verify(mockExecutor).submit(any(Runnable.class));
        verify(appender).newConnector(any(InetAddress.class), eq(port), anyLong(), eq(reconDelayMs));
    }

    @Test
    void start_whenMultipleErrors_reportAllAndDoNotStart() {
        appender.setRemoteHost(null);
        appender.setPort(-1);
        appender.setQueueSize(10);
        appender.start();
        assertFalse(appender.isStarted());
        verify(appender, times(2)).addError(anyString());
        verify(appender).addError(contains("No port was configured"));
        verify(appender).addError(contains("No remote host was configured"));
        verifyNoMoreInteractions(mockQueueFactory, mockExecutor);
    }

    @Test
    void start_whenReconnectionDelayZero_passesZeroToConnector() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(10);
        appender.setReconnectionDelay(new Duration(0));
        BlockingDeque<String> realDeque = new LinkedBlockingDeque<>();
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(realDeque);
        doReturn(mockConnector).when(appender).newConnector(any(), anyInt(), anyLong(), eq(0L));
        appender.start();
        assertTrue(appender.isStarted());
        verify(appender).newConnector(any(InetAddress.class), eq(4560), anyLong(), eq(0L));
    }

    @Test
    void start_whenReconnectionDelayNegative_forwardsNegativeValue() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(10);
        appender.setReconnectionDelay(new Duration(-5000));
        BlockingDeque<String> realDeque = new LinkedBlockingDeque<>();
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(eq(10))).thenReturn(realDeque);
        doReturn(mockConnector).when(appender).newConnector(any(), anyInt(), anyLong(), eq(-5000L));
        appender.start();
        assertTrue(appender.isStarted());
        verify(appender).newConnector(any(InetAddress.class), eq(4560), anyLong(), eq(-5000L));
    }

    @Test
    void start_withOnlyRemoteHostUsesDefaults() throws Exception {
        appender.setRemoteHost("localhost");
        // defaults: port=4560, queueSize=128, reconnectionDelay=30000
        BlockingDeque<String> realDeque = new LinkedBlockingDeque<>();
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(eq(128))).thenReturn(realDeque);
        doReturn(mockConnector).when(appender).newConnector(any(InetAddress.class), eq(4560), anyLong(), eq(30000L));
        appender.start();
        assertTrue(appender.isStarted());
        assertEquals(Integer.valueOf(4560), getField(appender, "port"));
        assertEquals(Integer.valueOf(128), getField(appender, "queueSize"));
        verify(mockQueueFactory).newLinkedBlockingDeque(eq(128));
        verify(appender).newConnector(any(InetAddress.class), eq(4560), anyLong(), eq(30000L));
    }

    @Test
    void start_whenQueueFactoryIsNull_throwsNPE() {
        // Construct appender with a null QueueFactory
        TestSocketAppender nullFactoryAppender = new TestSocketAppender(null, mockObjectWriterFactory);
        nullFactoryAppender.setRemoteHost("localhost");
        nullFactoryAppender.setPort(4560);
        nullFactoryAppender.setQueueSize(10);
        nullFactoryAppender.setContext(mockContext);
        when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        assertThrows(NullPointerException.class, nullFactoryAppender::start);
    }

    @Test
    void start_whenReconnectionDelayIsNull_throwsNPE() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(10);
        // force reconnectionDelay field to null via reflection
        setField(appender, "reconnectionDelay", null);
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(anyInt())).thenReturn(new LinkedBlockingDeque<>());
        assertThrows(NullPointerException.class, appender::start);
    }

    @Test
    void start_whenContextIsNull_throwsNPE() {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(10);
        // clear the context that was set in @BeforeEach
        try {
            var f = ContextAwareBase.class.getDeclaredField("context");
            f.setAccessible(true);
            f.set(appender, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        appender.setContext(null);
        assertThrows(NullPointerException.class, appender::start);
    }

    @Test
    void start_whenExecutorServiceIsNull_throwsNPE() {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(10);
        // executor is null
        when(mockContext.getExecutorService()).thenReturn(null);
        assertThrows(NullPointerException.class, appender::start);
    }

    @Test
    void start_whenExecutorRejectsSubmission_propagatesException() {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(10);
        Mockito.<BlockingDeque<String>>when(mockQueueFactory.newLinkedBlockingDeque(anyInt())).thenReturn(new LinkedBlockingDeque<>());
        doReturn(mockConnector).when(appender).newConnector(any(), anyInt(), anyLong(), anyLong());
        when(mockExecutor.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("Rejected"));
        assertThrows(RejectedExecutionException.class, appender::start);
    }
}