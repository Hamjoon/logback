package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class FileAppender_writeOut_14_SBTest {

    /**
     * A minimal FileAppender that records whether {@code safeWriteOut} was invoked.
     * It uses a simple layout that returns the event string unchanged.
     */
    private static class TestFileAppender extends FileAppender<String> {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean safeWriteOutCalled = false;

        TestFileAppender() {
            // simple layout: just return the event string
            setLayout(new LayoutBase<String>() {
                @Override
                public String doLayout(String event) {
                    return event;
                }

                @Override
                public void start() {
                    // no-op
                }
            });
        }

        @Override
        protected void safeWriteOut(String event) throws IOException {
            safeWriteOutCalled = true;
            // deliberately do NOT write to the main output stream
        }

        @Override
        public void start() {
            // avoid file handling – just use the in‑memory stream
            setOutputStream(baos);
            super.start();
        }

        boolean isSafeWriteOutCalled() {
            return safeWriteOutCalled;
        }

        String getWrittenContent() {
            return baos.toString();
        }

        void reset() {
            safeWriteOutCalled = false;
            baos.reset();
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        TestFileAppender appender = new TestFileAppender();

        // -----------------------------------------------------------------
        // 1) prudent = false  →  super.writeOut(event) should write to stream
        // -----------------------------------------------------------------
        appender.setPrudent(false);
        appender.start();
        Method writeOut = FileAppender.class.getDeclaredMethod("writeOut", Object.class);
        writeOut.setAccessible(true);
        writeOut.invoke(appender, "first-event");

        assertFalse("safeWriteOut must NOT be called when prudent is false", appender.isSafeWriteOutCalled());
        assertEquals("first-event", appender.getWrittenContent());

        // -----------------------------------------------------------------
        // 2) prudent = true  →  safeWriteOut(event) should be called, no stream write
        // -----------------------------------------------------------------
        appender.reset();
        appender.setPrudent(true);
        // No need to restart – the output stream is already set
        writeOut.invoke(appender, "second-event");

        assertTrue("safeWriteOut must be called when prudent is true", appender.isSafeWriteOutCalled());
        assertEquals("Stream must remain unchanged when prudent is true", "", appender.getWrittenContent());
    }
}
