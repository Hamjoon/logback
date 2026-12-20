package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.Serializable;
import java.net.ServerSocket;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_append_Test {

    // ----- Mocks & collaborators ------------------------------------------------
    @Mock
    ServerListener<RemoteReceiverClient> mockListener;

    @Mock
    ServerRunner<RemoteReceiverClient> mockRunner;

    @Mock
    PreSerializationTransformer<String> mockPst;

    @Mock
    RemoteReceiverClient mockClient;

    // concrete subclass used for testing
    TestAppender appender;

    // spy to verify protected calls
    TestAppender spyAppender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that injects mocked collaborators.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final ServerListener<RemoteReceiverClient> injectedListener;

        private final ServerRunner<RemoteReceiverClient> injectedRunner;

        private final PreSerializationTransformer<String> injectedPst;

        TestAppender(ServerListener<RemoteReceiverClient> listener, ServerRunner<RemoteReceiverClient> runner, PreSerializationTransformer<String> pst) {
            this.injectedListener = listener;
            this.injectedRunner = runner;
            this.injectedPst = pst;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return injectedListener;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return injectedRunner;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return injectedPst;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for the purpose of the test; the spy will verify the call.
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Lenient stubbing – it may be unused in some tests (e.g. null event test)
        lenient().when(mockPst.transform(anyString())).thenReturn("SERIALIZED");
        // Build a concrete appender that injects our mocks
        appender = new TestAppender(mockListener, mockRunner, mockPst);
        // Spy it so we can verify protected method invocations
        spyAppender = Mockito.spy(appender);
        // The real start() does not initialise the private runner because the
        // appender is not fully configured (no port/socket).  We therefore
        // inject the mocked runner directly via reflection.
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(spyAppender, mockRunner);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to clean up any internal state.
        spyAppender.stop();
    }

    // -------------------------------------------------------------------------
    @Test
    void append_nullEvent_isIgnored() {
        // Act
        spyAppender.append(null);
        // Verify that none of the processing steps were triggered.
        verify(spyAppender, never()).postProcessEvent(any());
        verify(mockPst, never()).transform(any());
        verify(mockRunner, never()).accept(any());
    }

    @Test
    void append_nonNullEvent_isProcessedAndOfferedToClient() {
        // Arrange
        String event = "test-event";
        // Act
        spyAppender.append(event);
        // 1. postProcessEvent must be called with the original event.
        verify(spyAppender, times(1)).postProcessEvent(event);
        // 2. The event must be transformed by the PST.
        verify(mockPst, times(1)).transform(event);
        // 3. The runner must receive a ClientVisitor.
        ArgumentCaptor<ClientVisitor> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        verify(mockRunner, times(1)).accept(visitorCaptor.capture());
        // 4. Visiting a client must result in the serialized event being offered.
        ClientVisitor<RemoteReceiverClient> visitor = visitorCaptor.getValue();
        assertNotNull(visitor, "ClientVisitor should not be null");
        visitor.visit(mockClient);
        verify(mockClient, times(1)).offer("SERIALIZED");
    }

    @Test
    void append_transformReturnsNull_offersNullToClient() {
        // Arrange – make the transformer return null for this specific event.
        String event = "test-event";
        when(mockPst.transform(event)).thenReturn(null);
        // Act
        spyAppender.append(event);
        // Verify post‑processing and transformation were still performed.
        verify(spyAppender, times(1)).postProcessEvent(event);
        verify(mockPst, times(1)).transform(event);
        // Capture the visitor that the runner received.
        ArgumentCaptor<ClientVisitor> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        verify(mockRunner).accept(visitorCaptor.capture());
        // Visiting the client must forward the *null* payload.
        ClientVisitor<RemoteReceiverClient> visitor = visitorCaptor.getValue();
        visitor.visit(mockClient);
        verify(mockClient, times(1)).offer(null);
    }

    @Test
    void append_withoutStart_throwsNullPointerException() {
        // Create a fresh appender but deliberately do NOT start it.
        TestAppender rawAppender = new TestAppender(mockListener, mockRunner, mockPst);
        TestAppender notStartedSpy = Mockito.spy(rawAppender);
        String event = "msg";
        // The runner is still null, so a NPE is expected when `accept` is invoked.
        NullPointerException npe = assertThrows(NullPointerException.class, () -> notStartedSpy.append(event), "Appending without starting the appender should throw NPE");
        assertNotNull(npe);
        // Even though the NPE occurs later, the method should have already called
        // the protected hooks.
        verify(notStartedSpy, times(1)).postProcessEvent(event);
        verify(mockPst, times(1)).transform(event);
        // No interaction with the runner because it is null.
        verify(mockRunner, never()).accept(any());
    }
}
