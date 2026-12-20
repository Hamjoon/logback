package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class SyslogAppenderBaseTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal Layout implementation that returns a pre‑configured string.
     */
    private static class TestLayout implements Layout<String> {
        private final String message;

        TestLayout(String message) {
            this.message = message;
        }

        @Override
        public String doLayout(String event) {
            return message;
        }

        // The remaining Layout methods are not used by the tests.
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
     * In‑memory SyslogOutputStream that captures written bytes.
     */
    private static class InMemorySyslogOutputStream extends SyslogOutputStream {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        InMemorySyslogOutputStream() throws UnknownHostException, SocketException {
            // “localhost” works for both IPv4 and IPv6 and does not require a real syslog server.
            super("localhost", SyslogConstants.SYSLOG_PORT);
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
            // No‑op – data is already in the byte array.
        }

        @Override
        public void close() {
            // No‑op for the test.
        }

        /** Returns the bytes that have been written so far. */
        byte[] getBytes() {
            return baos.toByteArray();
        }

        /** Simulates a system datagram buffer size used by SyslogAppenderBase.start(). */
        public int getSendBufferSize() {
            return 1024; // a deterministic value for the tests
        }
    }

    /**
     * Concrete implementation of the abstract SyslogAppenderBase used for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {
        private final InMemorySyslogOutputStream fakeSos;

        TestSyslogAppender(InMemorySyslogOutputStream fakeSos) {
            this.fakeSos = fakeSos;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Return the pre‑created in‑memory stream.
            return fakeSos;
        }

        @Override
        public Layout<String> buildLayout() {
            // The layout will be supplied by the test case via setLayout() or by the default
            // implementation that returns a layout returning null.
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not needed for the current test suite.
            return 0;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for facilityStringToint()                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFacilityStringTointValidValues() {
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_MAIL, SyslogAppenderBase.facilityStringToint("MaIl"));
        assertEquals(SyslogConstants.LOG_DAEMON, SyslogAppenderBase.facilityStringToint("daemon"));
        assertEquals(SyslogConstants.LOG_AUTH, SyslogAppenderBase.facilityStringToint("AUTH"));
        assertEquals(SyslogConstants.LOG_SYSLOG, SyslogAppenderBase.facilityStringToint("syslog"));
        assertEquals(SyslogConstants.LOG_LPR, SyslogAppenderBase.facilityStringToint("lpr"));
        assertEquals(SyslogConstants.LOG_NEWS, SyslogAppenderBase.facilityStringToint("news"));
        assertEquals(SyslogConstants.LOG_UUCP, SyslogAppenderBase.facilityStringToint("uUcp"));
        assertEquals(SyslogConstants.LOG_CRON, SyslogAppenderBase.facilityStringToint("cron"));
        assertEquals(SyslogConstants.LOG_AUTHPRIV, SyslogAppenderBase.facilityStringToint("authpriv"));
        assertEquals(SyslogConstants.LOG_FTP, SyslogAppenderBase.facilityStringToint("FTP"));
        assertEquals(SyslogConstants.LOG_NTP, SyslogAppenderBase.facilityStringToint("ntp"));
        assertEquals(SyslogConstants.LOG_AUDIT, SyslogAppenderBase.facilityStringToint("audit"));
        assertEquals(SyslogConstants.LOG_ALERT, SyslogAppenderBase.facilityStringToint("alert"));
        assertEquals(SyslogConstants.LOG_CLOCK, SyslogAppenderBase.facilityStringToint("clock"));
        assertEquals(SyslogConstants.LOG_LOCAL0, SyslogAppenderBase.facilityStringToint("local0"));
        assertEquals(SyslogConstants.LOG_LOCAL1, SyslogAppenderBase.facilityStringToint("LOCAL1"));
        assertEquals(SyslogConstants.LOG_LOCAL2, SyslogAppenderBase.facilityStringToint("Local2"));
        assertEquals(SyslogConstants.LOG_LOCAL3, SyslogAppenderBase.facilityStringToint("local3"));
        assertEquals(SyslogConstants.LOG_LOCAL4, SyslogAppenderBase.facilityStringToint("LOCAL4"));
        assertEquals(SyslogConstants.LOG_LOCAL5, SyslogAppenderBase.facilityStringToint("local5"));
        assertEquals(SyslogConstants.LOG_LOCAL6, SyslogAppenderBase.facilityStringToint("LOCAL6"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("local7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringTointInvalidValue() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    /* --------------------------------------------------------------------- */
    /* Basic getter / setter tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetSyslogHost() {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());
    }

    @Test
    public void testGetSetFacility() {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setFacility("LOCAL3");
        assertEquals("LOCAL3", appender.getFacility());
    }

    @Test
    public void testGetSetPort() {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testGetSetMaxMessageSize() {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setMaxMessageSize(777);
        assertEquals(777, appender.getMaxMessageSize());
    }

    @Test
    public void testGetSetSuffixPattern() {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());
    }

    @Test
    public void testGetSetCharset() {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        Charset utf8 = StandardCharsets.UTF_8;
        appender.setCharset(utf8);
        assertEquals(utf8, appender.getCharset());
    }

    /* --------------------------------------------------------------------- */
    /* start() behaviour                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenFacilityMissing() {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        // No facility is set – start() should not mark the appender as started.
        appender.setSyslogHost("localhost");
        appender.start();
        assertFalse(appender.isStarted());
        // Because start() aborted, the internal SyslogOutputStream must stay null.
        assertNull(appender.sos);
    }

    @Test
    public void testStartInitialisesDefaults() {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        // Do not set charset – we expect the default charset to be used.
        appender.start();

        assertTrue(appender.isStarted());
        // charset should have been set to the platform default
        assertNotNull(appender.getCharset());

        // maxMessageSize should be derived from the fake send‑buffer size (1024)
        assertEquals(1024, appender.getMaxMessageSize());

        // The layout is built lazily – because buildLayout() returns null,
        // the appender will use the default (null) layout. For the purpose of this
        // test we only verify that no exception was thrown.
        assertNull(appender.getLayout());
    }

    /* --------------------------------------------------------------------- */
    /* append() behaviour                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendWritesMessageWhenStarted() throws Exception {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setFacility("LOCAL0");
        appender.setSyslogHost("localhost");
        // Use a layout that returns a known string.
        appender.layout = new TestLayout("hello world");
        appender.start();

        // Append a dummy event – the layout does not use the event object.
        appender.doAppend("ignored-event");

        byte[] written = sos.getBytes();
        String result = new String(written, appender.getCharset());
        assertEquals("hello world", result);
    }

    @Test
    public void testAppendTruncatesWhenMessageExceedsMaxMessageSize() throws Exception {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setFacility("LOCAL1");
        appender.setSyslogHost("localhost");
        appender.setMaxMessageSize(5); // force a small limit
        appender.layout = new TestLayout("1234567890");
        appender.start();

        appender.doAppend("event");
        byte[] written = sos.getBytes();
        String result = new String(written, appender.getCharset());
        assertEquals("12345", result); // only the first 5 characters should survive
    }

    @Test
    public void testAppendIgnoresNullLayoutResult() throws Exception {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setFacility("LOCAL2");
        appender.setSyslogHost("localhost");
        // Layout that returns null.
        appender.layout = new TestLayout(null);
        appender.start();

        appender.doAppend("event");
        // No bytes should have been written.
        assertEquals(0, sos.getBytes().length);
    }

    @Test
    public void testAppendDoesNothingWhenAppenderNotStarted() throws Exception {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        // No start() call – appender remains stopped.
        appender.layout = new TestLayout("should not be written");
        // Directly invoke the protected append() via reflection (or simply call doAppend,
        // which internally checks isStarted()).
        appender.doAppend("event");
        // The internal stream must stay untouched.
        assertEquals(0, sos.getBytes().length);
    }

    /* --------------------------------------------------------------------- */
    /* stop() – resource cleanup                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStopClosesSyslogOutputStream() throws Exception {
        InMemorySyslogOutputStream sos = new InMemorySyslogOutputStream() {
            private boolean closed = false;

            @Override
            public void close() {
                closed = true;
            }

            boolean isClosed() {
                return closed;
            }
        };
        TestSyslogAppender appender = new TestSyslogAppender(sos);
        appender.setFacility("LOCAL3");
        appender.setSyslogHost("localhost");
        appender.start();

        appender.stop();
        // The overridden close() should have been invoked.
        assertTrue(((InMemorySyslogOutputStream) appender.sos).isClosed());
        assertFalse(appender.isStarted());
    }
}
