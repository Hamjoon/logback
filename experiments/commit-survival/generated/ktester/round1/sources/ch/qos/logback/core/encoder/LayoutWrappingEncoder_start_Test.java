package ch.qos.logback.core.encoder;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Layout;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_start_Test {

    @Mock
    ContextAware // a generic ContextAware that is NOT an OutputStreamAppender
    nonAppenderParent;

    @Mock
    OutputStreamAppender<Object> // mock that also implements ContextAware
    outputStreamAppender;

    LayoutWrappingEncoder<Object> encoder;

    /**
     * The layout used to format the event.
     */
//     private Layout<E> layout;

    /**
     * Optional flag that indicates whether the underlying stream should be flushed
     *  after each event.  {@code null} means “not set”.
     */
    private Boolean immediateFlush;

    /**
     * The parent component (usually an appender) that may receive the flag.
     */
    private ContextAware parent;

    @BeforeEach
    void setupBeforeEach() {
        // Use a spy so we can verify protected addWarn/addError calls
        encoder = spy(new LayoutWrappingEncoder<>());
        // The encoder requires a layout; set the mocked layout here.
        encoder.setLayout(layout);
    }

    /**
     * Setter used by the configuration system.
     */
//     public void setLayout(Layout<E> layout) {
//         encoder.setLayout(l);
//     }

//     public Layout<E> getLayout() {
//         return layout;
//     }

    /**
     * Stores the immediateFlush flag.  No warning is emitted here – the warning
     * is emitted once during {@link #start()} if the flag is actually used.
     */
//     public void setImmediateFlush(boolean immediateFlush) {
//         encoder.setImmediateFlush(flag);
//     }

    public Boolean getImmediateFlush() {
        return immediateFlush;
    }

    /**
     * Allows the test (and the framework) to set the parent component.
     */
//     public void setParent(ContextAware parent) {
//         encoder.setParent(p);
//     }

    @Test
    void start_WithImmediateFlush_AndParentIsOutputStreamAppender() {
        // GIVEN
        encoder.setImmediateFlush(true);
        encoder.setParent(outputStreamAppender);
        // WHEN
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should be marked as started");
        // verify that the appender received the immediateFlush flag
        verify(outputStreamAppender, times(1)).setImmediateFlush(true);
        // verify that a warning was logged by the encoder
        verify(encoder, times(1)).addWarn(contains("immediateFlush"));
    }

    @Test
    void start_WithImmediateFlush_AndParentIsNotOutputStreamAppender() {
        // GIVEN
        encoder.setImmediateFlush(false);
        encoder.setParent(nonAppenderParent);
        // WHEN
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should be marked as started");
        // No attempt to set immediateFlush on a non‑appender parent
        verifyNoInteractions(nonAppenderParent);
        // Verify that an error was reported
        verify(encoder, times(1)).addError(contains("immediateFlush"));
    }

    @Test
    void start_WithoutImmediateFlush_DoesNotInteractWithParentOrLog() {
        // GIVEN
        // immediateFlush remains unset (default)
        encoder.setParent(outputStreamAppender);
        // WHEN
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should be marked as started");
        // No interaction with the parent because immediateFlush is null
        verifyNoInteractions(outputStreamAppender);
        // No warnings or errors should be emitted
        verify(encoder, never()).addWarn(anyString());
        verify(encoder, never()).addError(anyString());
    }

    @Test
    void start_WithImmediateFlushTrue_AndParentIsNotOutputStreamAppender() {
        // GIVEN: immediateFlush = true but parent does NOT implement OutputStreamAppender
        encoder.setImmediateFlush(true);
        encoder.setParent(nonAppenderParent);
        // WHEN
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should be marked as started");
        // No interaction with the non‑appender parent
        verifyNoInteractions(nonAppenderParent);
        // An error should be logged because the parent cannot accept the flag
        verify(encoder, times(1)).addError(contains("immediateFlush"));
        // No warning should be emitted (warning is only for successful cast)
        verify(encoder, never()).addWarn(anyString());
    }

    @Test
    void start_ImmediateFlushTrue_ParentThrowsIllegalStateException() {
        // GIVEN: parent is an OutputStreamAppender that throws IllegalStateException
        encoder.setImmediateFlush(true);
        encoder.setParent(outputStreamAppender);
        doThrow(new IllegalStateException("boom")).when(outputStreamAppender).setImmediateFlush(true);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, encoder::start, "Expected start() to propagate IllegalStateException");
        assertEquals("boom", thrown.getMessage());
        // The encoder must not be marked as started because the exception aborts the method
        assertFalse(encoder.isStarted(), "Encoder should not be started after exception");
        // The warning about setting immediateFlush is logged before the exception propagates
        verify(encoder, times(1)).addWarn(contains("immediateFlush"));
        // No error should be logged because the exception occurs after the warning
        verify(encoder, never()).addError(anyString());
    }

    @Test
    void start_ImmediateFlushFalse_ParentThrowsNullPointerException() {
        // GIVEN: parent is an OutputStreamAppender that throws NullPointerException
        encoder.setImmediateFlush(false);
        encoder.setParent(outputStreamAppender);
        doThrow(new NullPointerException("null parent")).when(outputStreamAppender).setImmediateFlush(false);
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, encoder::start, "Expected start() to propagate NullPointerException");
        assertEquals("null parent", thrown.getMessage());
        // The encoder must remain not started
        assertFalse(encoder.isStarted(), "Encoder should not be started after exception");
        // The warning should still be logged before the exception propagates
        verify(encoder, times(1)).addWarn(contains("immediateFlush"));
        // No error should be logged
        verify(encoder, never()).addError(anyString());
    }

//     @Override
//     public void start() {
//         // -----------------------------------------------------------------
//         // 1. Verify that a layout has been supplied.
//         // -----------------------------------------------------------------
//         if (layout == null) {
//             addError("No layout set for the LayoutWrappingEncoder.");
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 2. Propagate the immediateFlush flag, if it has been set.
//         // -----------------------------------------------------------------
//         if (immediateFlush != null) {
//             if (parent instanceof OutputStreamAppender) {
//                 // Emit the single warning expected by the tests.
//                 addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
//                 // The warning must be logged *before* the call that might throw.
//                 ((OutputStreamAppender<?>) parent).setImmediateFlush(immediateFlush);
//             } else {
//                 // Parent cannot accept the flag – report an error.
//                 addError("Parent does not implement OutputStreamAppender, cannot set immediateFlush.");
//             }
//         }
//         // -----------------------------------------------------------------
//         // 3. Finally start the encoder (sets the started flag in EncoderBase).
//         // -----------------------------------------------------------------
//         super.start();
//     }

//     @Override
//     public byte[] encode(E event) {
//         if (layout == null) {
//             return null;
//         }
//         String txt = layout.doLayout(event);
//         if (txt == null) {
//             return null;
//         }
//         return txt.getBytes(getCharset());
//     }

//     @Override
//     public void close() {
//         // No resources to release.
//     }
}