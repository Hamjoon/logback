package ch.qos.logback.core.net.server;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import javax.net.ServerSocketFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import javax.net.ServerSocketFactory;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_append_Test {

    @Mock
    private PreSerializationTransformer<String> mockPst;

    @Mock
    private ServerRunner<RemoteReceiverClient> mockRunner;

    @Mock
    private RemoteReceiverClient mockClient;

    private TestAppender appender;

    /**
     * A concrete appender used only for testing the {@code append} logic.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;

        TestAppender(PreSerializationTransformer<String> pst) {
            this.pst = pst;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for the test – we only want to verify that the method is invoked.
        }

        /* The following abstract methods are not exercised by the {@code append}
         * tests, therefore simple stubs are sufficient. */
        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(java.net.ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return ServerSocketFactory.getDefault();
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create the concrete appender and inject the mocked ServerRunner via reflection.
        appender = new TestAppender(mockPst);
        // The private field 'runner' inside AbstractServerSocketAppender must contain the
        // mock so that the append() method can delegate to it.
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, mockRunner);
    }

    private static Stream<Arguments> provideEvents() {
        return Stream.of(Arguments.of("event-1", "payload-1"), // numeric payload (autoboxed)
        Arguments.of("event-2", 12345), Arguments.of("event-3", null));
    }

    @Test
    void append_NullEvent_IsIgnored() {
        // Act
        appender.append(null);
        // Assert – nothing should be delegated to the runner or the transformer.
        verifyNoInteractions(mockPst, mockRunner);
    }

    @Test
    void append_ValidEvent_TransformsAndOffersToClient() {
        // Arrange
        String event = "test-event";
        Serializable transformed = "serialized-event";
        when(mockPst.transform(event)).thenReturn(transformed);
        // Capture the ClientVisitor passed to the runner.
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        // Act
        appender.append(event);
        // Verify transformation.
        verify(mockPst, times(1)).transform(event);
        // Verify that the runner received a visitor.
        verify(mockRunner, times(1)).accept(visitorCaptor.capture());
        // Simulate the server delivering the event to a client.
        ClientVisitor<RemoteReceiverClient> capturedVisitor = visitorCaptor.getValue();
        assertNotNull(capturedVisitor, "ClientVisitor should not be null");
        capturedVisitor.visit(mockClient);
        // The client must receive the transformed (serializable) event.
        verify(mockClient, times(1)).offer(transformed);
    }

    @Test
    void append_TransformerReturnsNull_ClientReceivesNull() {
        // Arrange
        String event = "event-with-null-payload";
        when(mockPst.transform(event)).thenReturn(null);
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        // Act
        appender.append(event);
        // Verify transformation was called.
        verify(mockPst, times(1)).transform(event);
        verify(mockRunner, times(1)).accept(visitorCaptor.capture());
        // Deliver to client.
        visitorCaptor.getValue().visit(mockClient);
        // Client should be offered a null payload.
        verify(mockClient, times(1)).offer(isNull());
    }

    @Test
    void append_TransformerThrows_RuntimeExceptionPropagates() {
        // Arrange
        String event = "bad-event";
        RuntimeException boom = new RuntimeException("transform failure");
        when(mockPst.transform(event)).thenThrow(boom);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.append(event));
        assertSame(boom, thrown, "Exception from transformer must propagate unchanged");
        // Verify that the runner was never contacted.
        verifyNoInteractions(mockRunner);
    }

    @Test
    void append_PostProcessEvent_IsInvokedExactlyOnce() {
        // Use a spy to verify the protected hook.
        TestAppender spyAppender = spy(new TestAppender(mockPst));
        // Re‑inject the mocked runner into the spy instance.
        try {
            Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
            runnerField.setAccessible(true);
            runnerField.set(spyAppender, mockRunner);
        } catch (Exception e) {
            fail("Failed to inject mock runner", e);
        }
        String event = "event-to-check-hook";
        Serializable transformed = "payload";
        when(mockPst.transform(event)).thenReturn(transformed);
        // Capture the visitor to trigger client.offer().
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        // Act
        spyAppender.append(event);
        // Verify postProcessEvent was called once.
        verify(spyAppender, times(1)).postProcessEvent(event);
        // Verify normal flow still works.
        verify(mockRunner, times(1)).accept(visitorCaptor.capture());
        visitorCaptor.getValue().visit(mockClient);
        verify(mockClient, times(1)).offer(transformed);
    }

    /**
     * Parameterized test that runs the same verification logic for several distinct
     * event strings. This demonstrates that the {@code append} method behaves
     * identically regardless of the concrete payload.
     */
    @ParameterizedTest
    @MethodSource("provideEvents")
    void append_MultipleEvents_AlwaysTransformsAndDelivers(String event, Serializable transformed) {
        // Arrange
        when(mockPst.transform(event)).thenReturn(transformed);
        ArgumentCaptor<ClientVisitor<RemoteReceiverClient>> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        // Act
        appender.append(event);
        // Verify transformation and delivery.
        verify(mockPst, times(1)).transform(event);
        verify(mockRunner, times(1)).accept(visitorCaptor.capture());
        // Simulate client reception.
        visitorCaptor.getValue().visit(mockClient);
        verify(mockClient, times(1)).offer(transformed);
        // Reset mocks for the next iteration.
        reset(mockPst, mockRunner, mockClient);
        // Re‑inject runner after reset.
        try {
            Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
            runnerField.setAccessible(true);
            runnerField.set(appender, mockRunner);
        } catch (Exception e) {
            fail("Failed to re‑inject mock runner", e);
        }
    }
}
