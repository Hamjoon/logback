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
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class OutputStreamAppender_subAppend_Test {

    private Context context;

    private TestAppender appender;

    private ByteArrayOutputStream baos;

    private Encoder<Object> encoder;

    /**
     * Simple concrete subclass that exposes the protected {@code subAppend}
     * method and lets us control the behaviour of {@code writeOut}.
     */
    static class TestAppender extends OutputStreamAppender<Object> {

        /**
         * Flag that indicates whether {@code writeOut} has been invoked.
         */
        boolean writeOutInvoked = false;

        /**
         * Optional checked exception that {@code writeOut} should throw.
         */
        IOException writeOutCheckedException = null;

        /**
         * Optional unchecked exception that {@code writeOut} should throw.
         */
        RuntimeException writeOutUncheckedException = null;

        /**
         * The event received by {@code writeOut}.
         */
        Object capturedEvent = null;

        @Override
        protected void writeOut(Object event) throws IOException {
            writeOutInvoked = true;
            capturedEvent = event;
            if (writeOutCheckedException != null) {
                throw writeOutCheckedException;
            }
            if (writeOutUncheckedException != null) {
                throw writeOutUncheckedException;
            }
            // normal path does nothing – the test does not depend on actual output
        }

        /**
         * Public wrapper so the test can call the protected method.
         */
        void callSubAppend(Object e) {
            super.subAppend(e);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        // a real (but inert) output stream – required for start()
        baos = new ByteArrayOutputStream();
        // mock encoder – the concrete implementation of encode() is irrelevant
        // because our TestAppender overrides writeOut().
        encoder = mock(Encoder.class);
        // No stubbing of encoder.encode() is required; the method is never invoked.
        appender = new TestAppender();
        appender.setContext(context);
        appender.setEncoder(encoder);
        appender.setOutputStream(baos);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> successfulEventProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    @Test
    void subAppendDoesNothingWhenAppenderNotStarted() {
        // Appender is deliberately NOT started.
        Object event = new Object();
        appender.callSubAppend(event);
        assertFalse(appender.writeOutInvoked, "writeOut must not be called when the appender is not started");
    }

    @Test
    void subAppendInvokesDeferredProcessingAndWriteOutWhenStarted() {
        // Arrange
        appender.start();
        // Create a mock event that implements DeferredProcessingAware
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);
        // Act
        appender.callSubAppend(event);
        // Assert
        verify(event, times(1)).prepareForDeferredProcessing();
        assertTrue(appender.writeOutInvoked, "writeOut should have been invoked");
        assertSame(event, appender.capturedEvent, "The event passed to writeOut must be the original event");
        assertTrue(appender.isStarted(), "Appender must remain started after successful writeOut");
    }

    @Test
    void subAppendHandlesIOExceptionAndStopsAppender() {
        // Arrange
        appender.start();
        appender.writeOutCheckedException = new IOException("simulated failure");
        Object event = new Object();
        // Act
        appender.callSubAppend(event);
        // Assert – the appender should have transitioned to the non‑started state
        assertFalse(appender.isStarted(), "Appender must be stopped after an IOException");
        // Verify that an ErrorStatus has been added to the StatusManager
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        boolean foundError = statusList.stream().anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("IO failure in appender"));
        assertTrue(foundError, "An ErrorStatus describing the I/O failure should be present");
    }

    @Test
    void subAppendInvokesWriteOutWithoutDeferredProcessingWhenEventNotDeferred() {
        // Arrange
        appender.start();
        // does NOT implement DeferredProcessingAware
        Object plainEvent = new Object();
        // Act
        appender.callSubAppend(plainEvent);
        // Assert
        assertTrue(appender.writeOutInvoked, "writeOut must be invoked for plain events");
        assertSame(plainEvent, appender.capturedEvent, "The event passed to writeOut must be the original plain event");
        // No interaction with DeferredProcessingAware is possible, just ensure no exception.
        assertTrue(appender.isStarted(), "Appender must stay started after successful writeOut");
    }

    @Test
    void subAppendDoesNothingWhenNotStartedEvenIfEventIsDeferred() {
        // Appender is NOT started.
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);
        appender.callSubAppend(event);
        // Neither prepareForDeferredProcessing nor writeOut should be called.
        verify(event, never()).prepareForDeferredProcessing();
        assertFalse(appender.writeOutInvoked, "writeOut must not be called when the appender is not started");
    }

    @Test
    void subAppendPropagatesNullPointerExceptionFromWriteOut() throws Exception {
        // Arrange
        appender.start();
        // Use a spy so we can force writeOut(null) to throw NPE
        TestAppender spyAppender = spy(appender);
        doThrow(new NullPointerException("null event")).when(spyAppender).writeOut(isNull());
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> spyAppender.callSubAppend(null), "NullPointerException should propagate out of subAppend");
        assertEquals("null event", npe.getMessage());
        // The appender must remain started because the exception is unchecked.
        assertTrue(spyAppender.isStarted(), "Appender should stay started after an unchecked exception");
        // No ErrorStatus should be added for unchecked exceptions.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream().anyMatch(s -> s instanceof ErrorStatus);
        assertFalse(hasError, "No ErrorStatus should be recorded for unchecked exceptions");
    }

    @Test
    void subAppendPropagatesRuntimeExceptionFromDeferredProcessing() {
        // Arrange
        appender.start();
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);
        doThrow(new IllegalArgumentException("bad state")).when(event).prepareForDeferredProcessing();
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.callSubAppend(event), "RuntimeException from prepareForDeferredProcessing should propagate");
        assertEquals("bad state", ex.getMessage());
        // The appender must stay started.
        assertTrue(appender.isStarted(), "Appender should stay started after an unchecked exception");
        // No ErrorStatus should be recorded.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream().anyMatch(s -> s instanceof ErrorStatus);
        assertFalse(hasError, "No ErrorStatus should be recorded for unchecked exceptions");
    }

    @Test
    void subAppendPropagatesUncheckedExceptionFromWriteOut() {
        // Arrange
        appender.start();
        TestAppender spyAppender = spy(appender);
        spyAppender.writeOutUncheckedException = new IllegalStateException("illegal state");
        // Act & Assert
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> spyAppender.callSubAppend(new Object()), "Unchecked exception from writeOut should propagate");
        assertEquals("illegal state", ise.getMessage());
        // The appender must remain started.
        assertTrue(spyAppender.isStarted(), "Appender should stay started after an unchecked exception");
        // No ErrorStatus should be added.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream().anyMatch(s -> s instanceof ErrorStatus);
        assertFalse(hasError, "No ErrorStatus should be recorded for unchecked exceptions");
    }

    @ParameterizedTest(name = "{index} => eventIsDeferred={0}")
    @MethodSource("successfulEventProvider")
    void subAppendSuccessfulPaths(boolean eventIsDeferred) {
        // Arrange
        appender.start();
        Object event;
        if (eventIsDeferred) {
            event = mock(DeferredProcessingAware.class);
        } else {
            event = new Object();
        }
        // Act
        appender.callSubAppend(event);
        // Assert common expectations
        assertTrue(appender.writeOutInvoked, "writeOut must be invoked");
        assertSame(event, appender.capturedEvent, "Captured event must be the original one");
        assertTrue(appender.isStarted(), "Appender stays started after successful writeOut");
        // Specific verification for deferred events
        if (eventIsDeferred) {
            verify((DeferredProcessingAware) event, times(1)).prepareForDeferredProcessing();
        }
    }
}