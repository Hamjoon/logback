package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Before;
import org.junit.Test;

import java.io.OutputStream;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBaseTest {

    /** --------------------------------------------------------------------
     *  Helper concrete implementation of the abstract SyslogAppenderBase.
     *  ----------------------------------------------------------------- */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            try {
                return new DummySyslogOutputStream();
            } catch (Exception e) {
                // Wrap checked exceptions into a RuntimeException – the test harness
                // does not expect these to be thrown.
                throw new RuntimeException(e);
            }
        }

        @Override
        public Layout<String> buildLayout() {
            return new TestLayout();
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Severity is not used by the current tests.
            return 0;
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal Layout implementation returning the event string unchanged.
     *  ----------------------------------------------------------------- */
    private static class TestLayout implements Layout<String> {

        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public String doLayout(String event) {
            return event;
        }

        // The remaining Layout methods are not needed for the tests – they
        // return harmless defaults.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /** --------------------------------------------------------------------
     *  Dummy SyslogOutputStream that captures written bytes in memory and
     *  records whether close() has been called.
     *  ----------------------------------------------------------------- */
    private static class DummySyslogOutputStream extends SyslogOutputStream {

        private final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        private boolean closed = false;

        public DummySyslogOutputStream() throws UnknownHostException, SocketException {
            // Bind to any free UDP port on localhost – this never fails on a normal
            // test machine.
            super("localhost", 0);
        }

        @Override
        public void write(int b) {
            baos.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            baos.write(b, off, len);
        }

        @Override
        public void flush() {
            // No‑op – data is already in the byte array.
        }

        @Override
        public void close() {
            closed = true;
        }

        /** Returns the data written to the stream as a String using the default charset. */
        public String getWrittenString(Charset charset) {
            return new String(baos.toByteArray(), charset);
        }

        /** Indicates whether close() has been invoked. */
        public boolean isClosed() {
            return closed;
        }
    }

    private TestSyslogAppender appender;
    private DummySyslogOutputStream dummyStream;

    @Before
    public void setUp() throws Exception {
        appender = new TestSyslogAppender();
        // The concrete appender creates the dummy stream lazily in start().
        // We force creation here so we can inspect it later.
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        // Retrieve the stream created during start().
        java.lang.reflect.Field f = SyslogAppenderBase.class.getDeclaredField("sos");
        f.setAccessible(true);
        dummyStream = (DummySyslogOutputStream) f.get(appender);
        assertNotNull("Dummy stream should have been created by start()", dummyStream);
    }

    /** ---------------------  Public getter / setter tests  --------------------- */

    @Test
    public void testSyslogHostGetterSetter() {
        appender.setSyslogHost("myhost.example.com");
        assertEquals("myhost.example.com", appender.getSyslogHost());
    }

    @Test
    public void testFacilityGetterSetter() {
        appender.setFacility("daemon");
        assertEquals("daemon", appender.getFacility());
    }

    @Test
    public void testPortGetterSetter() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testMaxMessageSizeGetterSetter() {
        appender.setMaxMessageSize(1024);
        assertEquals(1024, appender.getMaxMessageSize());
    }

    @Test
    public void testSuffixPatternGetterSetter() {
        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());
    }

    @Test
    public void testCharsetGetterSetter() {
        Charset utf16 = Charset.forName("UTF-16");
        appender.setCharset(utf16);
        assertEquals(utf16, appender.getCharset());
    }

    /** ---------------------  facilityStringToint tests  --------------------- */

    @Test
    public void testFacilityStringTointValidValues() {
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LoCaL7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringTointInvalidValue() {
        SyslogAppenderBase.facilityStringToint("INVALID_FACILITY");
    }

    @Test(expected = NullPointerException.class)
    public void testFacilityStringTointNull() {
        SyslogAppenderBase.facilityStringToint(null);
    }

    /** ---------------------  start() edge‑case tests  --------------------- */

    @Test
    public void testStartWithoutFacilityDoesNotStartAppender() {
        TestSyslogAppender a = new TestSyslogAppender();
        a.setSyslogHost("localhost"); // host is set, facility left null
        a.start();
        assertFalse("Appender should not be started when facility is missing", a.isStarted());
    }

    @Test
    public void testStartSetsDefaultCharsetWhenNoneProvided() {
        TestSyslogAppender a = new TestSyslogAppender();
        a.setFacility("USER");
        a.setSyslogHost("localhost");
        // explicitly clear charset
        a.setCharset(null);
        a.start();
        assertNotNull("Charset should be defaulted", a.getCharset());
        assertEquals(Charset.defaultCharset(), a.getCharset());
    }

    /** ---------------------  append() behavior tests  --------------------- */

    @Test
    public void testAppendWritesMessageToOutputStream() {
        String testMessage = "Hello Syslog";
        appender.append(testMessage);
        String written = dummyStream.getWrittenString(appender.getCharset());
        assertEquals(testMessage, written);
    }

    @Test
    public void testAppendTruncatesMessageWhenLongerThanMaxMessageSize() {
        // Force a small maxMessageSize to trigger truncation
        appender.setMaxMessageSize(5);
        String longMessage = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        appender.append(longMessage);
        String written = dummyStream.getWrittenString(appender.getCharset());
        assertEquals("ABCDE", written);
    }

    @Test
    public void testAppendIgnoresNullLayoutResult() {
        // Replace layout with one that returns null
        Layout<String> nullLayout = new Layout<String>() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
        };
        // Use reflection to inject the custom layout
        try {
            java.lang.reflect.Field f = SyslogAppenderBase.class.getDeclaredField("layout");
            f.setAccessible(true);
            f.set(appender, nullLayout);
        } catch (Exception e) {
            fail("Failed to inject null‑returning layout: " + e);
        }

        appender.append("any message");
        // Nothing should have been written
        assertEquals("", dummyStream.getWrittenString(appender.getCharset()));
    }

    @Test
    public void testAppendDoesNothingWhenAppenderNotStarted() {
        TestSyslogAppender notStarted = new TestSyslogAppender();
        notStarted.setFacility("USER");
        notStarted.setSyslogHost("localhost");
        // deliberately do NOT call start()
        notStarted.append("message");
        // The internal stream is null because start() never ran
        try {
            java.lang.reflect.Field f = SyslogAppenderBase.class.getDeclaredField("sos");
            f.setAccessible(true);
            assertNull("Output stream should be null when appender hasn't started", f.get(notStarted));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    /** ---------------------  stop() tests  --------------------- */

    @Test
    public void testStopClosesOutputStream() {
        appender.stop();
        assertTrue("Dummy stream should be closed after stop()", dummyStream.isClosed());
        assertFalse("Appender should report not started after stop()", appender.isStarted());
    }

    /** ---------------------  setLayout warning test  --------------------- */

    @Test
    public void testSetLayoutDoesNotReplaceExistingLayout() {
        Layout<String> newLayout = new TestLayout();
        Layout<String> oldLayout = appender.getLayout();
        appender.setLayout(newLayout);
        assertSame("Layout should remain unchanged after setLayout()", oldLayout, appender.getLayout());
    }

    /** ---------------------  postProcess hook test (default does nothing) --------------------- */

    @Test
    public void testPostProcessDefaultImplementationDoesNotThrow() {
        // The default implementation is empty; we just ensure it can be called
        // without side effects.
        try {
            appender.append("test");
        } catch (Exception e) {
            fail("Default postProcess should not throw any exception");
        }
    }
}
