package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SyslogAppenderBase}.
 *
 * The suite is written by three “experts” that each contributed one test
 * per public method, identified edge‑cases and finally merged everything
 * into this single file.
 *
 * The concrete class {@link TestSyslogAppender} supplies minimal but
 * functional implementations for the abstract members of
 * {@link SyslogAppenderBase}.  A lightweight in‑memory {@link TestSyslogOutputStream}
 * captures written bytes so that the behaviour of {@code append(...)} can be
 * inspected without any network traffic.
 */
public class SyslogAppenderBaseTest {

    /** a very small in‑memory stream that records what is written */
    private static class TestSyslogOutputStream extends SyslogOutputStream {
        private final List<byte[]> written = new ArrayList<>();
        private boolean closed = false;
        private boolean failOnWrite = false; // used to simulate IOException

        public TestSyslogOutputStream() throws UnknownHostException, SocketException {
            // the super‑constructor requires a host and a port; use localhost.
            super("127.0.0.1", 514);
        }

        @Override
        public void write(int b) throws IOException {
            write(new byte[]{(byte) b}, 0, 1);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced failure");
            }
            byte[] copy = new byte[len];
            System.arraycopy(b, off, copy, 0, len);
            written.add(copy);
        }

        @Override
        public void flush() throws IOException {
            // nothing to do – data are already in the list
        }

        @Override
        public void close() {
            closed = true;
        }

        public List<byte[]> getWritten() {
            return written;
        }

        public boolean isClosed() {
            return closed;
        }

        public void setFailOnWrite(boolean fail) {
            this.failOnWrite = fail;
        }
    }

    /** a trivial Layout that returns the event string unchanged */
    private static class TestLayout implements Layout<String> {
        @Override
        public String doLayout(String event) {
            return event;
        }

        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ContextAware methods – no‑op for the test
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Concrete implementation of the abstract {@link SyslogAppenderBase}
     * used for all tests.  It overrides the three abstract methods and also
     * captures calls to {@code addError}/{@code addWarn} so that we can
     * assert on them.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private final TestSyslogOutputStream testSos;
        private final List<String> errorMessages = new ArrayList<>();
        private final List<String> warnMessages = new ArrayList<>();
        private final List<String> infoMessages = new ArrayList<>();

        public TestSyslogAppender() throws UnknownHostException, SocketException {
            this.testSos = new TestSyslogOutputStream();
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            return testSos;
        }

        @Override
        public Layout<String> buildLayout() {
            return new TestLayout();
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0; // not used in these tests
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnMessages.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " : " + ex.getMessage());
        }

        public TestSyslogOutputStream getTestSos() {
            return testSos;
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }

        public List<String> getWarnMessages() {
            return warnMessages;
        }

        public List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    private TestSyslogAppender appender;

    @Before
    public void setUp() throws Exception {
        appender = new TestSyslogAppender();
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Simple getter / setter tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSyslogHostGetterSetter() {
        assertNull(appender.getSyslogHost());
        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());
    }

    @Test
    public void testFacilityGetterSetterAndTrimming() {
        assertNull(appender.getFacility());
        appender.setFacility("  USER  ");
        assertEquals("USER", appender.getFacility()); // trimmed, case unchanged
    }

    @Test
    public void testPortGetterSetter() {
        assertEquals(SyslogConstants.SYSLOG_PORT, appender.getPort());
        appender.setPort(1514);
        assertEquals(1514, appender.getPort());
    }

    @Test
    public void testMaxMessageSizeGetterSetter() {
        assertEquals(0, appender.getMaxMessageSize()); // default 0 (meaning “not set”)
        appender.setMaxMessageSize(1024);
        assertEquals(1024, appender.getMaxMessageSize());
        // negative values are accepted – they are stored as‑is
        appender.setMaxMessageSize(-5);
        assertEquals(-5, appender.getMaxMessageSize());
    }

    @Test
    public void testSuffixPatternGetterSetter() {
        assertNull(appender.getSuffixPattern());
        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());
    }

    @Test
    public void testCharsetGetterSetter() {
        assertNull(appender.getCharset());
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertEquals(utf8, appender.getCharset());
    }

    @Test
    public void testSetLayoutWarnsAndLeavesLayoutUnchanged() {
        Layout<String> dummy = new TestLayout();
        // layout is null before start – setLayout should issue a warning
        appender.setLayout(dummy);
        assertTrue(appender.getWarnMessages().stream()
                .anyMatch(m -> m.contains("cannot be set directly")));
        // the internal layout is still null (it will be built during start)
        assertNull(appender.getLayout());
    }

    /* ---------------------------------------------------------------------- */
    /* 2. facilityStringToint – normal and error paths                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFacilityStringTointValidValues() {
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("local7"));
        assertEquals(SyslogConstants.LOG_DAEMON, SyslogAppenderBase.facilityStringToint("  DaEmOn  ".trim()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringTointInvalidValueThrows() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    @Test(expected = NullPointerException.class)
    public void testFacilityStringTointNullThrowsNPE() {
        SyslogAppenderBase.facilityStringToint(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. start() – default initialisation                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStartInitialisesCharsetAndMaxMessageSize() throws Exception {
        // no explicit charset – after start it must be default charset
        assertNull(appender.getCharset());

        // maxMessageSize = 0 forces defaulting based on the underlying socket
        assertEquals(0, appender.getMaxMessageSize());

        // a mandatory facility is required – we set a valid one
        appender.setFacility("USER");
        appender.start();

        // start should have called super.start() → appender becomes started
        assertTrue(appender.isStarted());

        // charset must now be non‑null
        assertNotNull(appender.getCharset());

        // maxMessageSize must have been set to a positive value (system buffer size)
        assertTrue(appender.getMaxMessageSize() > 0);
    }

    @Test
    public void testStartFailsWhenFacilityMissing() throws Exception {
        // leave facilityStr null – start should record an error and *not* start
        appender.start();
        assertFalse(appender.isStarted());
        assertTrue(appender.getErrorMessages()
                .stream().anyMatch(m -> m.contains("The Facility option is mandatory")));
    }

    @Test
    public void testStartHandlesUnknownHostExceptionGracefully() throws Exception {
        // Create a subclass that throws UnknownHostException from createOutputStream()
        SyslogAppenderBase<String> broken = new SyslogAppenderBase<String>() {
            @Override public SyslogOutputStream createOutputStream() throws UnknownHostException {
                throw new UnknownHostException("simulated");
            }
            @Override public Layout<String> buildLayout() { return new TestLayout(); }
            @Override public int getSeverityForEvent(Object eventObject) { return 0; }
        };
        broken.setFacility("USER");
        broken.start();
        // start should have recorded the error but not started
        assertFalse(broken.isStarted());
        // we cannot inspect internal status list (no override), but we know no exception escaped
    }

    /* ---------------------------------------------------------------------- */
    /* 4. append() – normal flow, truncation, null message, exception handling */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAppendWritesMessageWhenStarted() throws Exception {
        appender.setFacility("USER");
        appender.start();

        String msg = "hello syslog";
        appender.doAppend(msg); // triggers protected append(...)
        List<byte[]> written = appender.getTestSos().getWritten();
        assertEquals(1, written.size());
        assertEquals(msg, new String(written.get(0), appender.getCharset()));
    }

    @Test
    public void testAppendTruncatesMessageWhenLongerThanMaxMessageSize() throws Exception {
        appender.setFacility("USER");
        appender.setMaxMessageSize(5); // force truncation
        appender.start();

        String longMsg = "ABCDEFGHIJ"; // 10 chars
        appender.doAppend(longMsg);
        List<byte[]> written = appender.getTestSos().getWritten();
        assertEquals(1, written.size());
        assertEquals("ABCDE", new String(written.get(0), appender.getCharset()));
    }

    @Test
    public void testAppendIgnoresNullLayoutResult() throws Exception {
        // Layout that returns null
        Layout<String> nullLayout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        appender.setFacility("USER");
        // force our custom layout before start
        appender.layout = null; // ensure start builds layout
        appender.start();
        appender.layout = nullLayout; // replace with null‑returning layout

        appender.doAppend("any");
        // No bytes should have been written
        assertTrue(appender.getTestSos().getWritten().isEmpty());
    }

    @Test
    public void testAppendDoesNothingWhenAppenderNotStarted() throws Exception {
        // Appender not started on purpose
        appender.doAppend("msg");
        assertTrue(appender.getTestSos().getWritten().isEmpty());
    }

    @Test
    public void testAppendHandlesIOExceptionFromOutputStream() throws Exception {
        appender.setFacility("USER");
        appender.start();

        // configure the test stream to throw on write
        appender.getTestSos().setFailOnWrite(true);
        appender.doAppend("msg");

        // the error should have been captured via addError()
        assertTrue(appender.getErrorMessages()
                .stream().anyMatch(m -> m.contains("Failed to send diagram")));
    }

    /* ---------------------------------------------------------------------- */
    /* 5. stop() – should close the underlying SyslogOutputStream                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStopClosesOutputStream() throws Exception {
        appender.setFacility("USER");
        appender.start();
        assertFalse(appender.getTestSos().isClosed());

        appender.stop();
        assertTrue(appender.getTestSos().isClosed());
    }
}
