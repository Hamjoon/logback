package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;

public class AsyncAppenderBase_preprocess_2_SBTest {

    @Test
    public void testPreprocess() {
        // Create a concrete AsyncAppenderBase that exposes the protected preprocess method
        TestAsyncAppender appender = new TestAsyncAppender();

        // 1. Verify that preprocess does not throw and does not interact with the mock
        // (current Logback versions no longer invoke prepareForDeferredProcessing here)
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);
        appender.doPreprocess(mockEvent);
        Mockito.verifyNoInteractions(mockEvent);

        // 2. Verify that preprocess does nothing (and does not throw) for a plain Object
        Object plainEvent = new Object();
        // Should not throw any exception
        appender.doPreprocess(plainEvent);
    }

    /**
     * Minimal concrete subclass of AsyncAppenderBase that makes {@code preprocess}
     * accessible for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {

        /** expose the protected method */
        void doPreprocess(Object e) {
            preprocess(e);
        }

        // ----------------------------------------------------------------------
        // The following methods are required to satisfy the abstract contract of
        // AsyncAppenderBase (which implements Appender and AppenderAttachable).
        // They are implemented as no‑ops because the test only exercises
        // {@code preprocess}.
        // ----------------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void append(Object e) {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void addAppender(Appender<Object> newAppender) {
            // no‑op
        }

        @Override
        public Iterator<Appender<Object>> iteratorForAppenders() {
            return Collections.emptyIterator();
        }

        @Override
        public boolean isAttached(Appender<Object> appender) {
            return false;
        }

        @Override
        public void detachAndStopAllAppenders() {
            // no‑op
        }

        @Override
        public boolean detachAppender(Appender<Object> appender) {
            return false;
        }

        @Override
        public boolean detachAppender(String name) {
            return false;
        }
    }
}
