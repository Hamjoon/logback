package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SyslogAppenderBase}.
 *
 * <p>The tests are written from the perspective of three “experts”.  Each
 * expert contributes a test case for a specific method; the final suite
 * aggregates all of them.  No external libraries are used – only the
 * classes and methods that appear in the supplied source code.</p>
 */
public class SyslogAppenderBaseTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete implementation of the abstract SyslogAppenderBase.    *
     * --------------------------------------------------------------------- */
    private static class TestableSyslogAppender extends SyslogAppenderBase<String> {

        /** capture all messages written by the appender */
        TestSyslogOutputStream testOutputStream = new TestSyslogOutputStream();

        /** simple layout that returns the event itself (or a configured string) */
        final TestLayout layout = new TestLayout();

        /** records calls to the ContextAwareBase error/info/warn methods */
        final Map<String, String> statusMap = new HashMap<>();

        @Override
        public SyslogOutputStream createOutputStream() {
            // Return our test double – it extends SyslogOutputStream but never touches the network.
            return testOutputStream;
        }

        @Override
        public Layout<String> buildLayout() {
            // The layout is already set in the test; this method should never be called when we set it.
            return layout;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Severity is irrelevant for the current tests.
            return 0;
        }

        /* ----------------------------------------------------------------- *
         * Override ContextAwareBase methods to capture status messages.     *
         * ----------------------------------------------------------------- */
        @Override
        public void addError(String msg) {
            statusMap.put("ERROR", msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            statusMap.put("ERROR", msg + " : " + ex.getMessage());
        }

        @Override
        public void addInfo(String msg) {
            statusMap.put("INFO", msg);
        }

        @Override
        public void addWarn(String msg) {
            statusMap.put("WARN", msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            statusMap.put("WARN", msg + " : " + ex.getMessage());
        }

        /* ----------------------------------------------------------------- *
         * Simple getters for the test code.                                 *
         * ----------------------------------------------------------------- */
        TestSyslogOutputStream getTestOutputStream() {
            return testOutputStream;
        }

        Map<String, String> getStatusMap() {
            return statusMap;
        }
    }

    /* --------------------------------------------------------------------- *
     * Minimal Layout implementation used by the tests.                     *
     * --------------------------------------------------------------------- */
    private static class TestLayout implements Layout<String> {

        /** value to be returned by {@link #doLayout(Object)} */
        private String returnValue = null;

        /** allow test code to set the layout's output */
        void setReturnValue(String value) {
            this.returnValue = value;
        }

        @Override
        public String doLayout(String event) {
            return returnValue;
        }

        // The remaining Layout methods are not used by SyslogAppenderBase.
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
    }

    /* --------------------------------------------------------------------- *
     * Test double for SyslogOutputStream – records written bytes without   *
     * performing any network I/O.                                           *
     * --------------------------------------------------------------------- */
    private static class TestSyslogOutputStream extends SyslogOutputStream {

        private final StringBuilder written = new StringBuilder();
        private boolean closed = false;
        private final int sendBufferSize = 1024; // arbitrary value for testing

        /** Constructor delegates to the real class (host/port are irrelevant). */
        TestSyslogOutputStream() {
            super("localhost", 0); // port 0 = let OS pick an available port
        }

        @Override
        public void write(int b) throws IOException {
            written.append((char) b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            written.append(new String(b, off, len));
        }

        @Override
        public void flush() throws IOException {
            // No‑op – data is already accumulated in the StringBuilder.
        }

        @Override
        public void close() {
            closed = true;
        }

        /** Helper to retrieve what has been written. */
        String getWritten() {
            return written.toString();
        }

        boolean isClosed() {
            return closed;
        }

        /** Expose a fake send‑buffer size used by SyslogAppenderBase.start(). */
        public int getSendBufferSize() {
            return sendBufferSize;
        }
    }

    private TestableSyslogAppender appender;

    @Before
    public void setUp() {
        appender = new TestableSyslogAppender();
        // Minimal required configuration for a successful start.
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.layout.setReturnValue("default-message");
        appender.setLayout(appender.layout); // triggers warning in real code – fine for test
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------------- *
     * 1. Expert‑A: validation of facilityStringToint()                       *
     * --------------------------------------------------------------------- */

    @Test
    public void facilityStringToint_validValues() {
        // A subset of known facilities – we only assert that no exception is thrown
        // and that a non‑negative integer is returned.
        String[] facilities = {
                "KERN", "USER", "MAIL", "DAEMON", "AUTH", "SYSLOG",
                "LPR", "NEWS", "UUCP", "CRON", "AUTHPRIV", "FTP",
                "NTP", "AUDIT", "ALERT", "CLOCK", "LOCAL0", "LOCAL7"
        };
        for (String f : facilities) {
            int value = SyslogAppenderBase.facilityStringToint(f);
            assertTrue("Facility " + f + " should map to a non‑negative int", value >= 0);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void facilityStringToint_invalidValue_throws() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    /* --------------------------------------------------------------------- *
     * 2. Expert‑B: start() behaviour when mandatory configuration is missing *
     * --------------------------------------------------------------------- */

    @Test
    public void start_withoutFacility_failsToStart_andAddsError() {
        // Remove facility – the appender must not start.
        appender.setFacility(null);
        appender.start();

        assertFalse("Appender should not be started when facility is missing", appender.isStarted());
        assertEquals("ERROR", appender.getStatusMap().keySet().iterator().next());
        assertTrue(appender.getStatusMap().get("ERROR").contains("The Facility option is mandatory"));
    }

    @Test
    public void start_withAllRequiredConfiguration_startsAndSetsDefaults() {
        // Ensure maxMessageSize is 0 so that start() computes a default.
        appender.setMaxMessageSize(0);
        appender.start();

        assertTrue("Appender should be started when configuration is complete", appender.isStarted());
        // The default maxMessageSize must be > 0 and not exceed the fake send buffer size.
        int defaultSize = appender.getMaxMessageSize();
        assertTrue("Default maxMessageSize should be positive", defaultSize > 0);
        assertTrue("Default maxMessageSize should not exceed send buffer size",
                defaultSize <= appender.getTestOutputStream().getSendBufferSize());
        // Charset should have been set to the platform default.
        assertNotNull(appender.getCharset());
    }

    /* --------------------------------------------------------------------- *
     * 3. Expert‑C: append() handling – normal flow, truncation and null msg *
     * --------------------------------------------------------------------- */

    @Test
    public void append_normalMessage_writtenExactlyOnce() {
        appender.setMaxMessageSize(0); // use default
        appender.layout.setReturnValue("Hello‑Syslog");
        appender.start();

        appender.doAppend("any-event");
        String written = appender.getTestOutputStream().getWritten();
        assertEquals("Hello‑Syslog", written);
    }

    @Test
    public void append_messageLongerThanMaxMessageSize_isTruncated() {
        appender.setMaxMessageSize(5); // force truncation
        appender.layout.setReturnValue("ABCDEFGHIJ"); // 10 chars
        appender.start();

        appender.doAppend("event");
        String written = appender.getTestOutputStream().getWritten();
        assertEquals("ABCDE", written);
    }

    @Test
    public void append_whenLayoutReturnsNull_nothingIsWritten() {
        appender.layout.setReturnValue(null);
        appender.start();

        appender.doAppend("event");
        assertEquals("No data should be written when layout returns null",
                "", appender.getTestOutputStream().getWritten());
    }

    /* --------------------------------------------------------------------- *
     * 4. Expert‑A (additional): stop() must close the underlying stream.    *
     * --------------------------------------------------------------------- */

    @Test
    public void stop_closesSyslogOutputStream() {
        appender.start();
        assertFalse("Stream should be open before stop()", appender.getTestOutputStream().isClosed());

        appender.stop();
        assertTrue("Stream must be closed after stop()", appender.getTestOutputStream().isClosed());
    }

    /* --------------------------------------------------------------------- *
     * 5. Expert‑B: getter / setter sanity checks                              *
     * --------------------------------------------------------------------- */

    @Test
    public void gettersAndSetters_workAsExpected() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());

        appender.setSuffixPattern("%msg%newline");
        assertEquals("%msg%newline", appender.getSuffixPattern());

        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertEquals(utf8, appender.getCharset());

        appender.setMaxMessageSize(2048);
        assertEquals(2048, appender.getMaxMessageSize());

        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());

        appender.setFacility("LOCAL3");
        assertEquals("LOCAL3", appender.getFacility());
    }

    /* --------------------------------------------------------------------- *
     * 6. Expert‑C: verify that setLayout() does not replace the internal   *
     *    layout but only emits a warning (as per the implementation).      *
     * --------------------------------------------------------------------- */

    @Test
    public void setLayout_emitsWarning_andDoesNotReplaceExistingLayout() {
        Layout<String> newLayout = new TestLayout();
        appender.setLayout(newLayout); // should only warn

        // The warning should be recorded.
        assertTrue(appender.getStatusMap().containsKey("WARN"));
        assertTrue(appender.getStatusMap().get("WARN")
                .contains("The layout of a SyslogAppender cannot be set directly"));

        // The original layout must remain unchanged.
        assertSame(appender.layout, appender.getLayout());
    }
}
