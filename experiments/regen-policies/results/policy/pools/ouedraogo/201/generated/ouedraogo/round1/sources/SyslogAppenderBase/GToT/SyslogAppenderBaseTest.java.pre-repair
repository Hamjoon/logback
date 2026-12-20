package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SyslogAppenderBase}.
 *
 * <p>The test class lives in the same package as the class under test so that it can
 * access the package‑private fields (layout, sos, maxMessageSize, …) without reflection.
 *
 * <p>All abstract members are supplied by the inner concrete class {@link TestSyslogAppender}
 * which uses a lightweight in‑memory {@link TestSyslogOutputStream} instead of a real
 * network socket.
 */
public class SyslogAppenderBaseTest {

    private static final String TEST_HOST = "localhost";

    /** Simple concrete implementation of {@link SyslogAppenderBase} for testing. */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // use the in‑memory test stream – it never touches the network
            return new TestSyslogOutputStream();
        }

        @Override
        public Layout<String> buildLayout() {
            // a trivial layout that just returns the event string
            return new Layout<String>() {
                @Override public String doLayout(String event) { return event; }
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
            };
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // not used in the current test suite
            return 0;
        }
    }

    /** In‑memory {@link SyslogOutputStream} that records everything written to it. */
    private static class TestSyslogOutputStream extends SyslogOutputStream {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean closed = false;
        private boolean failOnWrite = false; // for exception‑throwing scenario

        TestSyslogOutputStream() throws UnknownHostException, SocketException {
            super(TEST_HOST, 0); // host is resolved, port 0 lets the OS pick any free port
        }

        /** Enable forced {@link IOException} on the next write. */
        void setFailOnWrite(boolean fail) {
            this.failOnWrite = fail;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced write failure");
            }
            baos.write(b, off, len);
        }

        @Override
        public void write(int b) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced write failure");
            }
            baos.write(b);
        }

        @Override
        public void flush() throws IOException {
            // no‑op – data is already in the ByteArrayOutputStream
        }

        @Override
        public void close() {
            closed = true;
        }

        String getWrittenString(Charset charset) {
            return baos.toString(charset);
        }

        boolean isClosed() {
            return closed;
        }
    }

    private TestSyslogAppender appender;

    @Before
    public void setUp() {
        appender = new TestSyslogAppender();
        // mandatory properties for a successful start
        appender.setSyslogHost(TEST_HOST);
        appender.setFacility("USER");
    }

    /* --------------------------------------------------------------
     *  Simple getter / setter tests
     * -------------------------------------------------------------- */

    @Test
    public void testSyslogHostGetterSetter() {
        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());
    }

    @Test
    public void testFacilityGetterSetter() {
        appender.setFacility("  DaEmOn  "); // test trimming & case‑insensitivity
        assertEquals("DaEmOn", appender.getFacility());
    }

    @Test
    public void testPortGetterSetter() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testMaxMessageSizeGetterSetter() {
        appender.setMaxMessageSize(2048);
        assertEquals(2048, appender.getMaxMessageSize());
    }

    @Test
    public void testSuffixPatternGetterSetter() {
        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());
    }

    @Test
    public void testCharsetGetterSetter() {
        Charset cs = Charset.forName("US-ASCII");
        appender.setCharset(cs);
        assertEquals(cs, appender.getCharset());
    }

    @Test
    public void testSetLayoutDoesNotReplaceLayout() {
        Layout<String> dummy = appender.buildLayout(); // a valid layout instance
        appender.setLayout(dummy); // should only log a warning
        assertNull("layout field must stay null after calling setLayout()", appender.getLayout());
    }

    /* --------------------------------------------------------------
     *  Static utility method tests (facilityStringToint)
     * -------------------------------------------------------------- */

    @Test
    public void testFacilityStringToIntValidValues() {
        assertEquals(SyslogConstants.LOG_KERN,   SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER,   SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LoCaL7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringToIntInvalidValue() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    /* --------------------------------------------------------------
     *  Lifecycle tests (start / stop)
     * -------------------------------------------------------------- */

    @Test
    public void testStartInitialisesEverything() throws Exception {
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("SyslogOutputStream must be created", appender.sos);
        assertNotNull("Charset must be defaulted when not set", appender.charset);
        assertTrue("maxMessageSize should be set to a positive value", appender.maxMessageSize > 0);
    }

    @Test
    public void testStartFailsWhenFacilityMissing() {
        // facility is mandatory – remove it before start()
        appender.setFacility(null);
        appender.start();
        assertFalse("Appender must not start when facility is missing", appender.isStarted());
    }

    @Test
    public void testStopClosesOutputStream() {
        appender.start();
        TestSyslogOutputStream tos = (TestSyslogOutputStream) appender.sos;
        assertFalse("Stream should be open before stop()", tos.isClosed());

        appender.stop();
        assertTrue("Stream must be closed after stop()", tos.isClosed());
    }

    /* --------------------------------------------------------------
     *  Append / truncation / error handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testAppendWritesMessage() {
        appender.start();
        String msg = "simple log line";
        appender.doAppend(msg);

        TestSyslogOutputStream tos = (TestSyslogOutputStream) appender.sos;
        assertEquals(msg, tos.getWrittenString(appender.charset));
    }

    @Test
    public void testAppendTruncatesWhenMessageTooLong() {
        appender.setMaxMessageSize(10); // force a tiny limit
        appender.start();

        String longMsg = "this message is definitely longer than ten characters";
        appender.doAppend(longMsg);

        TestSyslogOutputStream tos = (TestSyslogOutputStream) appender.sos;
        assertEquals(longMsg.substring(0, 10), tos.getWrittenString(appender.charset));
    }

    @Test
    public void testAppendIgnoresNullLayoutResult() {
        // supply a layout that returns null
        appender.layout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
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
        };
        appender.start();

        appender.doAppend("any event");
        TestSyslogOutputStream tos = (TestSyslogOutputStream) appender.sos;
        assertEquals("No data should be written when layout returns null", "", tos.getWrittenString(appender.charset));
    }

    @Test
    public void testAppendHandlesIOExceptionGracefully() throws Exception {
        appender.start();
        TestSyslogOutputStream tos = (TestSyslogOutputStream) appender.sos;
        tos.setFailOnWrite(true); // force write() to throw

        // The append method catches the IOException and logs an error – it must not re‑throw.
        appender.doAppend("message causing IOException");
        // No assertion on internal status manager (complex), just ensure no exception escaped.
        assertTrue("Appender must stay started after an IOException", appender.isStarted());
    }
}
