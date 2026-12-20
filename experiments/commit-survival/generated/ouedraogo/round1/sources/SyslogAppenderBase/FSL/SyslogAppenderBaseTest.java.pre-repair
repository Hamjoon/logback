package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SyslogAppenderBase}.
 *
 * The tests use a concrete subclass that supplies:
 * <ul>
 *   <li>a trivial {@link Layout} that returns the event string unchanged,</li>
 *   <li>a {@link SyslogOutputStream} implementation that records the bytes written
 *       instead of sending them over the network,</li>
 *   <li>a dummy severity mapper.</li>
 * </ul>
 *
 * The tests cover:
 * <ul>
 *   <li>validation performed in {@code start()},</li>
 *   <li>default handling of {@code maxMessageSize},</li>
 *   <li>facility string conversion,</li>
 *   <li>message truncation in {@code append()},</li>
 *   <li>basic getter / setter behaviour,</li>
 *   <li>the warning emitted by {@code setLayout()}.</li>
 * </ul>
 */
public class SyslogAppenderBaseTest {

    /**
     * Minimal {@link Layout} implementation that simply returns the event
     * string unchanged. All other methods are no‑ops because they are not
     * used by the {@link SyslogAppenderBase} logic under test.
     */
    private static class EchoLayout implements Layout<String> {
        @Override public String doLayout(String event) { return event; }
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

    /**
     * {@link SyslogOutputStream} that records everything written to it in a
     * {@link ByteArrayOutputStream}. No network I/O is performed.
     */
    private static class RecordingSyslogOutputStream extends SyslogOutputStream {

        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        public RecordingSyslogOutputStream(String syslogHost, int port)
                throws UnknownHostException, SocketException {
            super(syslogHost, port);
        }

        @Override
        public void write(int b) throws IOException {
            buffer.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            buffer.write(b, off, len);
        }

        @Override
        public void flush() {
            // nothing to do – data is already in the buffer
        }

        public byte[] getWrittenBytes() {
            return buffer.toByteArray();
        }
    }

    /**
     * Concrete test implementation of {@link SyslogAppenderBase}.  The generic
     * type is {@code String} because the {@link EchoLayout} works with strings.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // The real socket is not used – the test will replace {@code sos}
            // with a {@link RecordingSyslogOutputStream} after {@code start()}.
            return new SyslogOutputStream("127.0.0.1", 9999);
        }

        @Override
        public Layout<String> buildLayout() {
            return new EchoLayout();
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Severity is irrelevant for the current tests.
            return 0;
        }
    }

    /**
     * Helper that creates a fully configured appender ready for {@code start()}.
     */
    private TestSyslogAppender createConfiguredAppender() {
        TestSyslogAppender appender = new TestSyslogAppender();
        // a context is required for the status handling inside AppenderBase
        Context ctx = new ContextBase();
        appender.setContext(ctx);
        appender.setFacility("USER");          // mandatory option
        appender.setSyslogHost("127.0.0.1");   // mandatory for real operation
        return appender;
    }

    @Test
    public void testStartFailsWhenFacilityMissing() {
        TestSyslogAppender appender = new TestSyslogAppender();
        Context ctx = new ContextBase();
        appender.setContext(ctx);
        // No facility is set – start() must detect the problem.
        appender.start();

        assertFalse("Appender should not be started when facility is missing", appender.isStarted());

        // The error message is added to the status manager; verify its presence.
        StatusManager sm = ctx.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        boolean found = errors.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("The Facility option is mandatory"));
        assertTrue("Expected error about missing facility", found);
    }

    @Test
    public void testStartInitialisesMaxMessageSizeWhenZero() {
        TestSyslogAppender appender = createConfiguredAppender();
        // Explicitly leave maxMessageSize at its default (0)
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("maxMessageSize should be set to a positive value", appender.getMaxMessageSize() > 0);
    }

    @Test
    public void testFacilityStringToIntValidValues() {
        // Use a subset of the documented facility names – the method must accept
        // any of them and return an int without throwing.
        String[] facilities = {
                "KERN", "USER", "MAIL", "DAEMON", "AUTH", "SYSLOG",
                "LPR", "NEWS", "UUCP", "CRON", "AUTHPRIV", "FTP",
                "NTP", "AUDIT", "ALERT", "CLOCK", "LOCAL0", "LOCAL7"
        };
        for (String f : facilities) {
            int value = SyslogAppenderBase.facilityStringToint(f);
            // The exact value is defined in SyslogConstants; we only assert that
            // the method returns without exception and that the value is non‑negative.
            assertTrue("Facility value should be non‑negative for " + f, value >= 0);
        }

        // Verify case‑insensitivity
        assertEquals(SyslogAppenderBase.facilityStringToint("user"),
                SyslogAppenderBase.facilityStringToint("USER"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringToIntInvalidValue() {
        SyslogAppenderBase.facilityStringToint("INVALID_FACILITY");
    }

    @Test
    public void testAppendTruncatesMessageAccordingToMaxMessageSize() throws Exception {
        TestSyslogAppender appender = createConfiguredAppender();
        // Set a small maxMessageSize to force truncation.
        appender.setMaxMessageSize(10);
        appender.start();

        // Replace the real socket with our recording implementation.
        RecordingSyslogOutputStream recorder = new RecordingSyslogOutputStream("127.0.0.1", 9999);
        appender.sos = recorder;

        // The layout simply returns the event string unchanged.
        String longMessage = "This message is definitely longer than ten characters";
        appender.doAppend(longMessage);

        byte[] written = recorder.getWrittenBytes();
        assertEquals("Written byte count must equal maxMessageSize", 10, written.length);
        String writtenString = new String(written, appender.getCharset() != null ? appender.getCharset() : Charset.defaultCharset());
        assertEquals("Message should be truncated to the first 10 characters",
                longMessage.substring(0, 10), writtenString);
    }

    @Test
    public void testGettersAndSetters() {
        TestSyslogAppender appender = new TestSyslogAppender();

        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());

        appender.setFacility("LOCAL3");
        assertEquals("LOCAL3", appender.getFacility());

        appender.setPort(12345);
        assertEquals(12345, appender.getPort());

        appender.setMaxMessageSize(5555);
        assertEquals(5555, appender.getMaxMessageSize());

        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());

        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertEquals(utf8, appender.getCharset());
    }

    @Test
    public void testSetLayoutEmitsWarningAndDoesNotReplaceLayout() {
        TestSyslogAppender appender = createConfiguredAppender();
        appender.start();

        Layout<String> originalLayout = appender.getLayout();
        // Attempt to replace the layout – the implementation should only emit a warning.
        Layout<String> dummy = new EchoLayout();
        appender.setLayout(dummy);

        assertSame("Layout must remain unchanged after setLayout()", originalLayout, appender.getLayout());

        // Verify that a warning was added to the status manager.
        StatusManager sm = appender.getContext().getStatusManager();
        List<Status> warnings = sm.getCopyOfStatusList();
        boolean found = warnings.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("cannot be set directly"));
        assertTrue("Expected a warning about setting layout directly", found);
    }
}
