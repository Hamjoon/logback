package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.Collections;

import static org.junit.Assert.*;

public class SyslogAppenderBaseTest {

    /**
     * Simple {@link Layout} implementation used by the tests.
     */
    private static class SimpleStringLayout implements Layout<String> {
        private final String toReturn;
        SimpleStringLayout(String toReturn) {
            this.toReturn = toReturn;
        }
        @Override public String doLayout(String event) { return toReturn; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * A {@link SyslogOutputStream} that records everything written to it
     * into an internal {@link ByteArrayOutputStream}.  No real network
     * activity is performed.
     */
    private static class RecordingSyslogOutputStream extends SyslogOutputStream {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        RecordingSyslogOutputStream() throws UnknownHostException, SocketException {
            // The super‑constructor tries to open a UDP socket.  Using localhost
            // and port 0 (let the OS pick a free port) works on all platforms.
            super("127.0.0.1", 0);
        }

        @Override
        public void write(int b) throws IOException {
            baos.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            baos.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            // no‑op – the data is already in memory
        }

        @Override
        public void close() {
            // no‑op
        }

        byte[] getWrittenBytes() {
            return baos.toByteArray();
        }
    }

    /**
     * Concrete implementation of the abstract {@link SyslogAppenderBase}
     * used for the unit tests.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {
        private final RecordingSyslogOutputStream recordingStream;
        private final Layout<String> layoutToUse;

        TestSyslogAppender(RecordingSyslogOutputStream stream, Layout<String> layout) {
            this.recordingStream = stream;
            this.layoutToUse = layout;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            return recordingStream;
        }

        @Override
        public Layout<String> buildLayout() {
            // The appender will call this only when the layout field is null.
            return layoutToUse;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0; // not relevant for the tests
        }

        // expose the recorded bytes for assertions
        byte[] getRecordedBytes() {
            return recordingStream.getWrittenBytes();
        }
    }

    /* --------------------------------------------------------------
     *  Tests for the static facilityStringToint conversion method
     * -------------------------------------------------------------- */
    @Test
    public void testFacilityStringToInt_knownValues() {
        assertEquals(SyslogConstants.LOG_KERN,   SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER,   SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LoCaL7"));
        assertEquals(SyslogConstants.LOG_AUTH,   SyslogAppenderBase.facilityStringToint("AUTH"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringToInt_unknownValue() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    /* --------------------------------------------------------------
     *  Basic getter / setter tests
     * -------------------------------------------------------------- */
    @Test
    public void testGetSetSyslogHost() {
        TestSyslogAppender appender = createAppender("dummy");
        appender.setSyslogHost("my.host");
        assertEquals("my.host", appender.getSyslogHost());
    }

    @Test
    public void testGetSetFacility() {
        TestSyslogAppender appender = createAppender("dummy");
        appender.setFacility("  LOCAL3  ");
        assertEquals("LOCAL3", appender.getFacility());
    }

    @Test
    public void testGetSetPort() {
        TestSyslogAppender appender = createAppender("dummy");
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testGetSetMaxMessageSize() {
        TestSyslogAppender appender = createAppender("dummy");
        appender.setMaxMessageSize(2048);
        assertEquals(2048, appender.getMaxMessageSize());
    }

    @Test
    public void testGetSetSuffixPattern() {
        TestSyslogAppender appender = createAppender("dummy");
        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());
    }

    @Test
    public void testGetSetCharset() {
        TestSyslogAppender appender = createAppender("dummy");
        Charset utf16 = Charset.forName("UTF-16");
        appender.setCharset(utf16);
        assertEquals(utf16, appender.getCharset());
    }

    @Test
    public void testSetLayoutDoesNotReplaceExistingLayout() throws Exception {
        Layout<String> firstLayout = new SimpleStringLayout("first");
        Layout<String> secondLayout = new SimpleStringLayout("second");
        RecordingSyslogOutputStream stream = new RecordingSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(stream, firstLayout);

        // start will cause buildLayout() to be called (because layout is null)
        appender.start();
        assertSame(firstLayout, appender.getLayout());

        // attempt to replace the layout – it should be ignored
        appender.setLayout(secondLayout);
        assertSame(firstLayout, appender.getLayout());

        appender.stop();
    }

    /* --------------------------------------------------------------
     *  Tests for the start() life‑cycle method
     * -------------------------------------------------------------- */
    @Test
    public void testStartWithoutFacilityFailsToStart() throws Exception {
        // facilityStr is left null → start() should not mark the appender as started
        RecordingSyslogOutputStream stream = new RecordingSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(stream,
                new SimpleStringLayout("msg"));
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartWithFacilityInitialisesDefaults() throws Exception {
        RecordingSyslogOutputStream stream = new RecordingSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(stream,
                new SimpleStringLayout("msg"));
        appender.setFacility("USER"); // mandatory option
        appender.start();

        // With a valid facility the appender must be started
        assertTrue(appender.isStarted());

        // charset must be set to a non‑null value (default charset)
        assertNotNull(appender.getCharset());

        // maxMessageSize is zero by default → it must be set to a positive value
        assertTrue(appender.getMaxMessageSize() > 0);

        appender.stop();
    }

    /* --------------------------------------------------------------
     *  Tests for the append() logic (including truncation and null msg)
     * -------------------------------------------------------------- */
    @Test
    public void testAppendWritesExactMessageWhenBelowLimit() throws Exception {
        String message = "short message";
        RecordingSyslogOutputStream stream = new RecordingSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(stream,
                new SimpleStringLayout(message));
        appender.setFacility("USER");
        appender.setMaxMessageSize(1000); // larger than message length
        appender.start();

        appender.doAppend("anyEvent");
        assertArrayEquals(message.getBytes(appender.getCharset()), appender.getRecordedBytes());

        appender.stop();
    }

    @Test
    public void testAppendTruncatesMessageWhenAboveLimit() throws Exception {
        String longMessage = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"; // 26 chars
        int limit = 10;
        RecordingSyslogOutputStream stream = new RecordingSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(stream,
                new SimpleStringLayout(longMessage));
        appender.setFacility("USER");
        appender.setMaxMessageSize(limit);
        appender.start();

        appender.doAppend("event");
        String expected = longMessage.substring(0, limit);
        assertArrayEquals(expected.getBytes(appender.getCharset()), appender.getRecordedBytes());

        appender.stop();
    }

    @Test
    public void testAppendIgnoresNullLayoutResult() throws Exception {
        RecordingSyslogOutputStream stream = new RecordingSyslogOutputStream();
        Layout<String> nullLayout = new SimpleStringLayout(null);
        TestSyslogAppender appender = new TestSyslogAppender(stream, nullLayout);
        appender.setFacility("USER");
        appender.start();

        appender.doAppend("event");
        // No bytes should have been written because layout returned null
        assertEquals(0, appender.getRecordedBytes().length);

        appender.stop();
    }

    @Test
    public void testAppendDoesNothingWhenAppenderNotStarted() throws Exception {
        RecordingSyslogOutputStream stream = new RecordingSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(stream,
                new SimpleStringLayout("msg"));
        // deliberately do NOT call start()
        appender.doAppend("event");
        assertEquals(0, appender.getRecordedBytes().length);
    }

    /* --------------------------------------------------------------
     *  Helper method to create an appender with a dummy layout.
     * -------------------------------------------------------------- */
    private TestSyslogAppender createAppender(String dummyMessage) {
        try {
            RecordingSyslogOutputStream stream = new RecordingSyslogOutputStream();
            Layout<String> layout = new SimpleStringLayout(dummyMessage);
            return new TestSyslogAppender(stream, layout);
        } catch (UnknownHostException | SocketException e) {
            throw new RuntimeException(e);
        }
    }
}
