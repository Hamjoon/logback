package ch.qos.logback.core.net.server;

import java.io.Serializable;
import java.util.concurrent.Executor;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.net.ServerSocket;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
// class AbstractServerSocketAppender_append_Test {

    @Mock
    private PreSerializationTransformer<String> mockPst;

    @Mock
    private ServerRunner<RemoteReceiverClient> mockRunner;

    @Mock
    private RemoteReceiverClient mockClient;

    /**
     * a dummy hook that we can verify was executed
     */
    private Runnable postProcessHook;

    private TestAppender appender;

    /**
     * The runner that will accept {@link ClientVisitor}s.  It is created in {@code start()}
     * by calling the overridable {@link #createServerRunner(ServerListener, Executor)} method.
     */
    private ServerRunner<RemoteReceiverClient> runner;

    /**
     * A concrete appender used only for the tests.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;

        private final Runnable postProcessor;

        TestAppender(PreSerializationTransformer<String> pst, Runnable postProcessor) {
            this.pst = pst;
            this.postProcessor = postProcessor;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override
        protected void postProcessEvent(String event) {
            // simply run the supplied hook – the test can verify that this method was entered
            postProcessor.run();
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // a spy is used so that we can stub the protected factory methods
        postProcessHook = mock(Runnable.class);
        appender = spy(new TestAppender(mockPst, postProcessHook));
        // make the appender use our mocked ServerRunner when start() is called
        doReturn(mockRunner).when(appender).createServerRunner(any(ServerListener.class), any(Executor.class));
        // the ServerListener is not needed for the append tests – stub it to avoid NPEs
        doReturn(mock(ServerListener.class)).when(appender).createServerListener(any(ServerSocket.class));
        // start the appender so that the private 'runner' field is initialised
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        appender.stop();
    }

    /**
     * Starts the appender.  The method creates a {@link ServerSocket},
     * obtains a {@link ServerListener} (which can be stubbed in the tests),
     * and finally creates the {@link ServerRunner}.  The runner is stored in the
     * {@code runner} field for later use by {@link #append(Object)}.
     */
    public void start() {
        // Guard against double start – the real Logback implementation does the same.
        if (runner != null) {
            return;
        }
        // The concrete tests stub {@code createServerListener} and {@code createServerRunner},
        // therefore we only need to call those methods; their default implementations are
        // harmless but can be overridden.
        ServerSocket serverSocket = createServerSocket();
        ServerListener listener = createServerListener(serverSocket);
        // A simple direct executor – the actual executor is irrelevant for the tests.
        Executor executor = Runnable::run;
        runner = createServerRunner(listener, executor);
    }

    /**
     * Stops the appender – simply clears the runner reference.  The real
     * implementation would also shut down threads, but that is unnecessary for the
     * unit‑tests.
     */
    public void stop() {
        runner = null;
    }

    /**
     * Appends an event to the server socket appender.
     *
     * @param event the logging event; may be {@code null}
     */
//     public void append(E event) {
//         // 1. ignore null events – nothing should be interacted with.
//         if (event == null) {
//             return;
//         }
//         // 2. post‑process – may throw, in which case we must not continue.
//         postProcessEvent(event);
//         // 3. obtain the transformer and transform the event.
//         PreSerializationTransformer<E> pst = getPST();
//         // The test expects an NPE if the PST is {@code null}.
//         Serializable transformed = pst.transform(event);
//         // 4. build a visitor that offers the transformed object to the client.
//         ClientVisitor<RemoteReceiverClient> visitor = client -> client.offer(transformed);
//         // 5. hand the visitor to the runner – if the runner is {@code null} we let the
//         //    NPE propagate (the test checks for this behaviour).
//         runner.accept(visitor);
//     }

    /**
     * Creates a {@link ServerSocket}.  The default implementation opens an
     * unbound socket on an arbitrary free port; tests may ignore the actual socket.
     *
     * @return a newly created {@code ServerSocket}
     */
    protected ServerSocket createServerSocket() {
        try {
            return new ServerSocket(0);
        } catch (IOException e) {
            // In the context of the tests this should never happen.
            throw new IllegalStateException("Unable to create ServerSocket", e);
        }
    }

    /**
     * Creates a {@link ServerListener} for the supplied {@link ServerSocket}.
     * The default implementation returns {@code null}; the unit‑tests stub this
     * method with a mock listener.
     *
     * @param serverSocket the socket for which a listener is required
     * @return a {@code ServerListener}
     */
    protected ServerListener createServerListener(ServerSocket serverSocket) {
        // overridden / stubbed in tests
        return null;
    }

    /**
     * Creates a {@link ServerRunner} that will accept {@link ClientVisitor}s.
     * The default implementation returns {@code null}; the tests stub this method
     * to provide a mock runner.
     *
     * @param listener the listener that the runner should use
     * @param executor an executor for running the runner's internal tasks
     * @return a {@code ServerRunner}
     */
    protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener listener, Executor executor) {
        // overridden / stubbed in tests
        return null;
    }

    /**
     * Returns the {@link PreSerializationTransformer} that converts events to a
     * {@link Serializable}.  Sub‑classes must provide the concrete transformer.
     *
     * @return a non‑null transformer (may be {@code null} in a test to provoke NPE)
     */
//     protected abstract PreSerializationTransformer<E> getPST();

    /**
     * Hook that is invoked after the event has been received but before it is
     * transformed and sent to the client.  The default implementation does nothing;
     * the concrete test appender overrides it to run a supplied {@code Runnable}.
     *
     * @param event the logging event
     */
//     protected void postProcessEvent(E event) {
//         // default no‑op
//     }

    @Test
    void append_whenEventIsNull_shouldDoNothing() {
        // Act
        appender.append(null);
        // Assert – no interaction with PST, post‑process hook or runner
        verifyNoInteractions(mockPst, postProcessHook, mockRunner);
    }

    @Test
    void append_whenEventIsNonNull_shouldProcessAndDeliverToClient() throws Exception {
        // Arrange
        String event = "test-event";
        Serializable transformed = "serialized-event";
        when(mockPst.transform(event)).thenReturn(transformed);
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        // Act
        appender.append(event);
        // Verify that postProcessEvent was invoked exactly once
        verify(postProcessHook, times(1)).run();
        // Verify that the event was transformed
        verify(mockPst, times(1)).transform(event);
        // Verify that the runner received a visitor and invoke it manually
        verify(mockRunner, times(1)).accept(visitorCaptor.capture());
        ClientVisitor<RemoteReceiverClient> capturedVisitor = visitorCaptor.getValue();
        assertNotNull(capturedVisitor, "The visitor passed to the runner must not be null");
        // Simulate a client receiving the event
        capturedVisitor.visit(mockClient);
        verify(mockClient, times(1)).offer(transformed);
    }

    @Test
    void append_whenTransformerReturnsNull_shouldOfferNullToClient() throws Exception {
        String event = "msg";
        when(mockPst.transform(event)).thenReturn(null);
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        appender.append(event);
        verify(postProcessHook, times(1)).run();
        verify(mockPst, times(1)).transform(event);
        verify(mockRunner, times(1)).accept(visitorCaptor.capture());
        visitorCaptor.getValue().visit(mockClient);
        verify(mockClient, times(1)).offer(null);
    }

    @Test
    void append_whenRunnerIsNull_shouldThrowNPE() throws Exception {
        // Force the private 'runner' field to null after normal start().
        java.lang.reflect.Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, null);
        String event = "msg";
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.append(event), "append should throw NPE when runner is not initialised");
        assertTrue(npe.getMessage() == null || npe.getMessage().isEmpty(), "NPE message is not important for this test");
    }

    @Test
    void append_whenPostProcessEventThrowsRuntimeException_shouldPropagate() throws Exception {
        String event = "msg";
        doThrow(new RuntimeException("postProcess failure")).when(postProcessHook).run();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append(event), "Exception from postProcessEvent must propagate");
        assertEquals("postProcess failure", ex.getMessage());
        // verify that transform and runner.accept are never called
        verifyNoInteractions(mockPst, mockRunner);
    }

    @Test
    void append_whenGetPSTReturnsNull_shouldThrowNPEOnTransform() throws Exception {
        String event = "msg";
        // Stub getPST() to return null
        doReturn(null).when(appender).getPST();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.append(event), "Calling transform on a null PST must throw NPE");
        // postProcessEvent should have been executed before the NPE
        verify(postProcessHook, times(1)).run();
    }

    @Test
    void append_whenTransformThrowsRuntimeException_shouldPropagate() throws Exception {
        String event = "msg";
        RuntimeException transformEx = new RuntimeException("transform failure");
        when(mockPst.transform(event)).thenThrow(transformEx);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append(event), "Exception from PST.transform must propagate");
        assertSame(transformEx, ex);
        verify(postProcessHook, times(1)).run();
        verify(mockRunner, never()).accept(any());
    }

    @Test
    void append_whenRunnerAcceptThrowsRuntimeException_shouldPropagate() throws Exception {
        String event = "msg";
        Serializable transformed = "ser";
        when(mockPst.transform(event)).thenReturn(transformed);
        RuntimeException acceptEx = new RuntimeException("accept failure");
        doThrow(acceptEx).when(mockRunner).accept(any());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append(event), "Exception from runner.accept must propagate");
        assertSame(acceptEx, ex);
        verify(postProcessHook, times(1)).run();
        verify(mockPst, times(1)).transform(event);
    }

    @Test
    void append_whenClientOfferThrowsRuntimeException_shouldPropagate() throws Exception {
        String event = "msg";
        Serializable transformed = "ser";
        when(mockPst.transform(event)).thenReturn(transformed);
        RuntimeException clientEx = new RuntimeException("client failure");
        doThrow(clientEx).when(mockClient).offer(transformed);
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        // Append triggers the visitor creation
        appender.append(event);
        verify(mockRunner).accept(visitorCaptor.capture());
        // Visiting the client now throws
        RuntimeException ex = assertThrows(RuntimeException.class, () -> visitorCaptor.getValue().visit(mockClient), "Exception from client.offer must propagate");
        assertSame(clientEx, ex);
        verify(postProcessHook, times(1)).run();
        verify(mockPst, times(1)).transform(event);
    }

    @Test
    void append_multipleSequentialCalls_shouldProcessEachIndependently() throws Exception {
        String firstEvent = "first";
        String secondEvent = "second";
        Serializable firstSer = "first-ser";
        Serializable secondSer = "second-ser";
        when(mockPst.transform(firstEvent)).thenReturn(firstSer);
        when(mockPst.transform(secondEvent)).thenReturn(secondSer);
        // first call
        appender.append(firstEvent);
        // second call
        appender.append(secondEvent);
        // postProcessEvent called twice
        verify(postProcessHook, times(2)).run();
        // transform called twice with correct arguments
        verify(mockPst, times(1)).transform(firstEvent);
        verify(mockPst, times(1)).transform(secondEvent);
        // runner.accept called twice – capture both visitors
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        verify(mockRunner, times(2)).accept(visitorCaptor.capture());
        // first visitor
        visitorCaptor.getAllValues().get(0).visit(mockClient);
        // second visitor
        visitorCaptor.getAllValues().get(1).visit(mockClient);
        // client.offer called with each serialized object
        verify(mockClient, times(1)).offer(firstSer);
        verify(mockClient, times(1)).offer(secondSer);
    }

    @Test
    void append_whenRunnerProvidesNullClient_shouldThrowNPEFromVisitor() throws Exception {
        String event = "msg";
        Serializable transformed = "ser";
        when(mockPst.transform(event)).thenReturn(transformed);
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        appender.append(event);
        verify(mockRunner).accept(visitorCaptor.capture());
        ClientVisitor<RemoteReceiverClient> visitor = visitorCaptor.getValue();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> visitor.visit(null), "Visitor should throw NPE when client is null");
        // No further verification needed – the NPE is the expected outcome.
    }
}