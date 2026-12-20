package ch.qos.logback.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_subAppend_Test {

    private ContextBase context;

    private TestableOutputStreamAppender<Object> appender;

    /**
     * Simple concrete subclass that allows us to stub {@code writeOut}.
     */
    static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        @Override
        protected void writeOut(E event) throws IOException {
            // default implementation – will be overridden in tests via spying or subclassing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh context and appender for each test.
        context = new ContextBase();
        // Spy so we can verify calls to writeOut while still using the real logic for subAppend.
        appender = spy(new TestableOutputStreamAppender<>());
        appender.setContext(context);
        // Encoder is required for start(); its behaviour is irrelevant for subAppend.
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = mock(Encoder.class);
        // No stubbing is needed – the encoder is only required to be non‑null.
        appender.setEncoder(mockEncoder);
        // Use a harmless output stream – the real write is intercepted by the spy.
        appender.setOutputStream(new ByteArrayOutputStream());
        // Start the appender for the majority of tests.
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started in the test setup");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
        // Defensive second stop – harmless if already stopped.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void subAppend_whenAppenderNotStarted_doesNothing() throws Exception {
        // Arrange: stop the appender so that isStarted() returns false.
        appender.stop();
        assertFalse(appender.isStarted());
        // Use a plain event object – it does not implement DeferredProcessingAware.
        Object event = new Object();
        // Act
        appender.subAppend(event);
        // Assert: writeOut must never be called.
        verify(appender, never()).writeOut(any());
    }

    @Test
    void subAppend_whenEventIsDeferredProcessingAware_callsPrepareForDeferredProcessing() throws Exception {
        // Arrange
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);
        // Ensure the spy forwards to the real writeOut (which does nothing) after the
        // prepareForDeferredProcessing call.
        doNothing().when(appender).writeOut(any());
        // Act
        appender.subAppend(event);
        // Assert
        verify(event, times(1)).prepareForDeferredProcessing();
        verify(appender, times(1)).writeOut(event);
    }

    @Test
    void subAppend_whenWriteOutThrowsIOException_transitionsToStoppedAndAddsErrorStatus() throws Exception {
        // Arrange
        Object event = new Object();
        // Force writeOut to throw an IOException.
        doThrow(new IOException("simulated I/O failure")).when(appender).writeOut(any());
        // Act
        appender.subAppend(event);
        // Assert: the appender must have been stopped.
        assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
        // Verify that exactly one ErrorStatus was added to the StatusManager.
        StatusManager sm = context.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        long errorCount = statuses.stream().filter(s -> s instanceof ErrorStatus).filter(s -> s.getMessage().contains("IO failure in appender")).count();
        assertEquals(1L, errorCount, "Exactly one ErrorStatus should be recorded");
    }

    /* --------------------------------------------------------------
     * 2. Started + normal event
     * -------------------------------------------------------------- */
    @Test
    void subAppend_whenStartedAndNormalEvent_invokesWriteOutOnce() throws Exception {
        Object event = new Object();
        // Ensure the spy forwards to the (empty) implementation of writeOut.
        doNothing().when(appender).writeOut(any());
        appender.subAppend(event);
        // writeOut should be called exactly once with the supplied event.
        verify(appender, times(1)).writeOut(event);
        // No DeferredProcessingAware handling – nothing extra to verify.
        assertTrue(appender.isStarted(), "Appender should stay started after normal processing");
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be added for a successful write");
    }

    /* --------------------------------------------------------------
     * 3. Started + DeferredProcessingAware event (no exception)
     * -------------------------------------------------------------- */
    @Test
    void subAppend_whenEventIsDeferredProcessingAware_callsPrepareAndWriteOut() throws Exception {
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);
        doNothing().when(appender).writeOut(any());
        appender.subAppend(event);
        verify(event, times(1)).prepareForDeferredProcessing();
        verify(appender, times(1)).writeOut(event);
        assertTrue(appender.isStarted(), "Appender should stay started after successful processing");
    }

    /* --------------------------------------------------------------
     * 5. Started + DeferredProcessingAware event where writeOut throws IOException
     * -------------------------------------------------------------- */
    @Test
    void subAppend_whenDeferredEventWriteOutThrowsIOException_handlesErrorCorrectly() throws Exception {
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);
        doThrow(new IOException("simulated I/O failure")).when(appender).writeOut(any());
        appender.subAppend(event);
        // verify preparation was still called before the failure.
        verify(event, times(1)).prepareForDeferredProcessing();
        verify(appender, times(1)).writeOut(event);
        // Appender must be stopped and a single ErrorStatus added.
        assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
        StatusManager sm = context.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        long errorCount = statuses.stream().filter(s -> s instanceof ErrorStatus).filter(s -> s.getMessage().contains("IO failure in appender")).count();
        assertEquals(1L, errorCount, "Exactly one ErrorStatus should be recorded");
    }

    /* --------------------------------------------------------------
     * 6. Started + null event
     * -------------------------------------------------------------- */
    @Test
    void subAppend_whenStartedAndNullEvent_invokesWriteOutWithNull() throws Exception {
        // Stub writeOut to simply accept null without throwing.
        doNothing().when(appender).writeOut(isNull());
        appender.subAppend(null);
        // writeOut should be called once with a null argument.
        verify(appender, times(1)).writeOut(isNull());
        // No error status should be added and the appender stays started.
        assertTrue(appender.isStarted(), "Appender should stay started when writeOut handles null");
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No status should be added for a null event that is handled gracefully");
    }

    /* --------------------------------------------------------------
     * 7. Started + DeferredProcessingAware event whose preparation throws RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void subAppend_whenDeferredPrepareThrowsRuntimeException_propagatesAndLeavesAppenderStarted() throws Exception {
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);
        RuntimeException runtimeEx = new RuntimeException("prepare failure");
        doThrow(runtimeEx).when(event).prepareForDeferredProcessing();
        // The RuntimeException should propagate out of subAppend.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.subAppend(event), "RuntimeException from prepareForDeferredProcessing should propagate");
        assertSame(runtimeEx, thrown, "The propagated exception should be the one thrown by prepareForDeferredProcessing");
        // writeOut must never be called.
        verify(appender, never()).writeOut(any());
        // Appender must remain started and no ErrorStatus should be recorded.
        assertTrue(appender.isStarted(), "Appender should stay started when a RuntimeException occurs");
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No ErrorStatus should be added for a RuntimeException");
    }
}
