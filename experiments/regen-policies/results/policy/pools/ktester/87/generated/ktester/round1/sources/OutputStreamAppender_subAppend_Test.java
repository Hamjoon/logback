package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.StatusPrinter;
import ch.qos.logback.core.encoder.Encoder;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import
import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_subAppend_Test {

    /**
     * Minimal concrete implementation that lets us control {@code writeOut}.
     */
    static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        /**
         * Controls whether {@code writeOut} should throw an {@link IOException}.
         */
        boolean failOnWrite = false;

        /**
         * Captured event passed to {@code writeOut}.
         */
        E writtenEvent = null;

        @Override
        protected void writeOut(E event) throws IOException {
            if (failOnWrite) {
                throw new IOException("simulated write failure");
            }
            writtenEvent = event;
        }

        /**
         * Helper to reset the captured state between tests.
         */
        void reset() {
            writtenEvent = null;
            failOnWrite = false;
        }
    }

    /**
     * Simple {@link DeferredProcessingAware} implementation that records the call.
     */
    static class DeferredEvent implements DeferredProcessingAware {

        boolean prepared = false;

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /**
     * {@link DeferredProcessingAware} that throws a {@link RuntimeException}
     *  when {@code prepareForDeferredProcessing} is invoked.
     */
    static class BadDeferredEvent implements DeferredProcessingAware {

        @Override
        public void prepareForDeferredProcessing() {
            throw new RuntimeException("simulated runtime failure in deferred processing");
        }
    }

    @Test
    void subAppend_whenAppenderNotStarted_doesNothing()throws Exception {
        // Arrange
        TestableOutputStreamAppender<Object> appender = spy(new TestableOutputStreamAppender<>());
        // No call to start() → appender.isStarted() == false
        Object event = new Object();
        // Act
        appender.subAppend(event);
        // Assert
        // writeOut must never be invoked because the appender is not started.
        verify(appender, never()).writeOut(any());
    }

    @Test
    void subAppend_whenEventIsDeferredProcessingAware_preparesEvent() {
        // Arrange
        TestableOutputStreamAppender<DeferredEvent> appender = new TestableOutputStreamAppender<>();
        // Minimal context & encoder setup – encoder is not used by our overridden writeOut.
        appender.setContext(new ContextBase());
        appender.setEncoder(mock(Encoder.class));
        appender.setOutputStream(mock(OutputStream.class));
        // now isStarted() == true
        appender.start();
        DeferredEvent event = spy(new DeferredEvent());
        // Act
        appender.subAppend(event);
        // Assert
        // The event must have been asked to prepare for deferred processing.
        verify(event, times(1)).prepareForDeferredProcessing();
        // And writeOut should have received the same event.
        assertSame(event, appender.writtenEvent);
    }

    @Test
    void subAppend_whenWriteOutThrowsIOException_appenderStops() {
        // Arrange
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(new ContextBase());
        appender.setEncoder(mock(Encoder.class));
        appender.setOutputStream(mock(OutputStream.class));
        // appender is started
        appender.start();
        // Force writeOut to fail.
        appender.failOnWrite = true;
        // Act
        appender.subAppend(new Object());
        // Assert
        // After an IOException the appender must be marked as not started.
        Assertions.assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
        // Verify that an ErrorStatus was added to the StatusManager.
        StatusManager sm = appender.getContext().getStatusManager();
        boolean hasError = sm.getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR);
        Assertions.assertTrue(hasError, "An ErrorStatus should have been added to the StatusManager");
    }

    @Test
    void subAppend_whenDeferredProcessingThrowsRuntimeException_propagates() {
        // Arrange
        TestableOutputStreamAppender<BadDeferredEvent> appender = new TestableOutputStreamAppender<>();
        appender.setContext(new ContextBase());
        appender.setEncoder(mock(Encoder.class));
        appender.setOutputStream(mock(OutputStream.class));
        // appender is started
        appender.start();
        BadDeferredEvent event = new BadDeferredEvent();
        // Act & Assert
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, () -> appender.subAppend(event), "RuntimeException from prepareForDeferredProcessing should propagate");
        Assertions.assertEquals("simulated runtime failure in deferred processing", thrown.getMessage());
        // The appender must still be considered started because the exception is not caught.
        Assertions.assertTrue(appender.isStarted(), "Appender should remain started when a RuntimeException propagates");
    }

    @Test
    void subAppend_whenWriteOutThrowsRuntimeException_propagates()throws Exception {
        // Arrange
        TestableOutputStreamAppender<Object> realAppender = new TestableOutputStreamAppender<>();
        realAppender.setContext(new ContextBase());
        realAppender.setEncoder(mock(Encoder.class));
        realAppender.setOutputStream(mock(OutputStream.class));
        realAppender.start();
        // Spy to replace writeOut with a RuntimeException throwing stub.
        TestableOutputStreamAppender<Object> appender = spy(realAppender);
        doThrow(new RuntimeException("simulated runtime failure in writeOut")).when(appender).writeOut(any());
        // Act & Assert
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, () -> appender.subAppend(new Object()), "RuntimeException from writeOut should propagate");
        Assertions.assertEquals("simulated runtime failure in writeOut", thrown.getMessage());
        // The appender should still be started because subAppend does not catch RuntimeException.
        Assertions.assertTrue(appender.isStarted(), "Appender should remain started when a RuntimeException propagates");
    }
}