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
     * A minimal FileAppender that writes to an in‑memory stream.
     * It uses a simple layout that returns the event string unchanged.
     */
    private static class TestFileAppender extends FileAppender<String> {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        TestFileAppender() {
            // simple layout: just return the event string
            setLayout(new LayoutBase<String>() {
                @Override
                public String doLayout(String event) {
                    return event;
                }

                @Override
                public void start() {
                    // no‑op
                }
            });
        }

        @Override
        public void start() {
            // avoid file handling – just use the in‑memory stream
            setOutputStream(baos);
            super.start();
        }

        String getWrittenContent() {
            return baos.toString();
        }

        void reset() {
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

        assertEquals("first-event", appender.getWrittenContent());

        // -----------------------------------------------------------------
        // 2) prudent = true  →  safeWriteOut(event) is used internally,
        //    which does NOT write to the OutputStream we supplied.
        // -----------------------------------------------------------------
        appender.reset();
        appender.setPrudent(true);
        // No need to restart – the output stream is already set
        writeOut.invoke(appender, "second-event");

        assertEquals("Stream must remain unchanged when prudent is true", "", appender.getWrittenContent());
    }
}
