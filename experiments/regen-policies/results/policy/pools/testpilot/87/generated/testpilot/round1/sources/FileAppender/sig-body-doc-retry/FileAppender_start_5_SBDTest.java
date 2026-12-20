package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.OutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileAppender#start()}.
 */
public class FileAppender_start_5_SBDTest {

    @Test
    public void testStart() {
        // ---------- case 1 : file property is set, no errors ----------
        TestFileAppender appenderWithFile = new TestFileAppender();
        appenderWithFile.setContext(new ContextBase());
        appenderWithFile.setFile("target/testFileAppender_start_5_SBDTest.log");
        appenderWithFile.setEncoder(new DummyEncoder());
        appenderWithFile.start();

        // the appender should be started
        assertTrue("Appender should be started when file is set and no errors occur", appenderWithFile.isStarted());
        // openFile must have been called with the exact file name
        assertEquals("target/testFileAppender_start_5_SBDTest.log", appenderWithFile.openedFile);
        // no error messages should have been recorded
        assertTrue("No errors should have been recorded", appenderWithFile.errors.isEmpty());

        // ---------- case 2 : file property is NOT set ----------
        TestFileAppender appenderWithoutFile = new TestFileAppender();
        appenderWithoutFile.setContext(new ContextBase());
        appenderWithoutFile.setEncoder(new DummyEncoder());
        appenderWithoutFile.start();

        // the appender must NOT be started
        assertFalse("Appender must not be started when file property is missing", appenderWithoutFile.isStarted());
        // an appropriate error message must have been recorded
        assertThat(appenderWithoutFile.errors,
                Matchers.hasItem(Matchers.containsString("\"File\" property not set")));
    }

    /**
     * Minimal concrete subclass of {@link FileAppender} that records the
     * arguments passed to {@code openFile} and captures error messages.
     */
    private static class TestFileAppender extends FileAppender<Object> {
        String openedFile = null;
        final List<String> errors = new ArrayList<>();

        @Override
        public void openFile(String filename) throws IOException {
            // Record the file name that the appender tries to open.
            this.openedFile = filename;
        }

        @Override
        protected void addError(String msg) {
            errors.add(msg);
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            errors.add(msg);
        }

        // Suppress other logging methods to keep the test output clean.
        @Override
        protected void addInfo(String msg) { /* no‑op */ }

        @Override
        protected void addWarn(String msg) { /* no‑op */ }
    }

    /**
     * Very small {@link Encoder} implementation that does nothing but
     * satisfies the contract required by {@link FileAppender}.
     */
    private static class DummyEncoder implements Encoder<Object> {
        private boolean started = false;

        @Override
        public void init(OutputStream os) { /* no‑op */ }

        @Override
        public void doEncode(Object event) throws IOException { /* no‑op */ }

        @Override
        public void close() { /* no‑op */ }

        @Override
        public void start() { started = true; }

        @Override
        public void stop() { started = false; }

        @Override
        public boolean isStarted() { return started; }

        @Override
        public byte[] headerBytes() { return new byte[0]; }

        @Override
        public byte[] footerBytes() { return new byte[0]; }
    }
}
