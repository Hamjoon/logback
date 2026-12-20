package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.List;

import static org.junit.Assert.*;

public class SyslogAppenderBaseTest {

    /** --------------------------------------------------------------------
     *  Helper classes used only by the tests
     *  --------------------------------------------------------------------
     */

    /** A very small Layout implementation that simply returns the event's
     *  {@code toString()} value.  The other Layout methods are no‑ops because
     *  they are not used by {@link SyslogAppenderBase}. */
    private static class SimpleStringLayout implements Layout<String> {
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

    /** A concrete {@link SyslogOutputStream} that records everything written
     *  into an internal buffer so that the test can inspect it. */
    private static class RecordingSyslogOutputStream extends SyslogOutputStream {
        private final StringBuilder written = new StringBuilder();
        private final int fakeSendBufferSize;

        public RecordingSyslogOutputStream(String host, int port, int fakeSendBufferSize)
                throws UnknownHostException, SocketException {
            super(host, port);
            this.fakeSendBufferSize = fakeSendBufferSize;
        }

        /** The real SyslogOutputStream has a method {@code getSendBufferSize()};
         *  we expose the same behaviour via a public helper that simply returns
         *  the value we supplied in the constructor. */
        public int getSendBufferSize() {
            return fakeSendBufferSize;
        }

        @Override
        public void write(int b) throws IOException {
            written.append((char) b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            written.append(new String(b, off, len, getCharset()));
        }

        public String getWritten() {
            return written.toString();
        }
    }

    /** Concrete subclass of the abstract {@link SyslogAppenderBase} used for
     *  testing.  All abstract methods are implemented with the simplest
     *  possible behaviour. */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {
        private final int fakeSendBufferSize;
        private RecordingSyslogOutputStream createdStream;
        private boolean forceWriteException = false;

        TestSyslogAppender(int fakeSendBufferSize) {
            this.fakeSendBufferSize = fakeSendBufferSize;
        }

        /** Allows a test to simulate an {@link IOException} during write. */
        void setForceWriteException(boolean flag) {
            this.forceWriteException = flag;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            createdStream = new RecordingSyslogOutputStream(getSyslogHost() == null ? "localhost" : getSyslogHost(),
                    getPort(), fakeSendBufferSize) {
                @Override
                public void write(byte[] b, int off, int len) throws IOException {
                    if (forceWriteException) {
                        throw new IOException("forced write failure");
                    }
                    super.write(b, off, len);
                }

                @Override
                public void write(int b) throws IOException {
                    if (forceWriteException) {
                        throw new IOException("forced write failure");
                    }
                    super.write(b);
                }
            };
            return createdStream;
        }

        @Override
        public Layout<String> buildLayout() {
            return new SimpleStringLayout();
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0; // not used in current tests
        }

        /** Expose the internal {@link RecordingSyslogOutputStream} for assertions. */
        RecordingSyslogOutputStream getRecordingStream() {
            return createdStream;
        }
    }

    /** --------------------------------------------------------------------
     *  Test fixtures
     *  --------------------------------------------------------------------
     */

    private TestSyslogAppender appender;

    @Before
    public void setUp() {
        // Use a small fake send‑buffer size so that default‑max‑message logic is easy to verify.
        appender = new TestSyslogAppender(256);
    }

    /** --------------------------------------------------------------------
     *  1.  Public accessor / mutator methods
     *  --------------------------------------------------------------------
     */

    @Test
    public void testSyslogHostGetterSetter() {
        assertNull(appender.getSyslogHost());
        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());
    }

    @Test
    public void testFacilityGetterSetterTrimsInput() {
        assertNull(appender.getFacility());
        appender.setFacility("  USER  ");
        assertEquals("USER", appender.getFacility());
    }

    @Test
    public void testPortGetterSetter() {
        assertEquals(SyslogConstants.SYSLOG_PORT, appender.getPort());
        appender.setPort(9999);
        assertEquals(9999, appender.getPort());
    }

    @Test
    public void testMaxMessageSizeGetterSetter() {
        assertEquals(0, appender.getMaxMessageSize());
        appender.setMaxMessageSize(1234);
        assertEquals(1234, appender.getMaxMessageSize());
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
    public void testSetLayoutAddsWarnAndLeavesLayoutUnchanged() {
        Layout<String> original = appender.buildLayout();
        appender.setLayout(original);   // this should only log a warning
        assertSame(original, appender.getLayout());
    }

    /** --------------------------------------------------------------------
     *  2.  start() – normal initialisation path
     *  --------------------------------------------------------------------
     */

    @Test
    public void testStartInitialisesDefaultsWhenAllRequiredOptionsAreSet() {
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        // maxMessageSize left at 0 so defaulting logic should run
        appender.start();

        assertTrue(appender.isStarted());
        // default charset should be set (non‑null)
        assertNotNull(appender.getCharset());

        // because we faked the send‑buffer size to 256, maxMessageSize must be 256
        assertEquals(256, appender.getMaxMessageSize());

        // layout must be non‑null (either supplied or built)
        assertNotNull(appender.getLayout());

        // a SyslogOutputStream must have been created
        assertNotNull(appender.getRecordingStream());
    }

    @Test
    public void testStartFailsWhenFacilityIsMissing() {
        appender.setSyslogHost("localhost");
        appender.start();

        // start should not have succeeded because facility is mandatory
        assertFalse(appender.isStarted());

        // maxMessageSize must stay at its default (0) because start aborted early
        assertEquals(0, appender.getMaxMessageSize());
    }

    @Test
    public void testStartKeepsUserDefinedMaxMessageSizeEvenIfLargerThanSystemBuffer() {
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        // deliberately set a value larger than the fake buffer size (256)
        appender.setMaxMessageSize(1024);
        appender.start();

        assertTrue(appender.isStarted());
        // the value we set must be retained – the appender only warns, it does not change it
        assertEquals(1024, appender.getMaxMessageSize());
    }

    /** --------------------------------------------------------------------
     *  3.  append() – normal operation
     *  --------------------------------------------------------------------
     */

    @Test
    public void testAppendWritesMessageWhenStarted() {
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        String testMsg = "Hello Syslog";
        appender.doAppend(testMsg); // triggers protected append()

        RecordingSyslogOutputStream out = appender.getRecordingStream();
        assertNotNull(out);
        assertEquals(testMsg, out.getWritten());
    }

    @Test
    public void testAppendTruncatesMessageExceedingMaxMessageSize() {
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.setMaxMessageSize(5); // very small limit
        appender.start();

        String longMsg = "ABCDEFGHIJ";
        appender.doAppend(longMsg);

        RecordingSyslogOutputStream out = appender.getRecordingStream();
        assertNotNull(out);
        // only first 5 characters should be sent
        assertEquals("ABCDE", out.getWritten());
    }

    @Test
    public void testAppendIgnoresNullLayoutResult() {
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        // custom layout that returns null
        appender.setLayout(new Layout<String>() {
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
        });
        appender.start();

        appender.doAppend("anything");
        RecordingSyslogOutputStream out = appender.getRecordingStream();
        // No data should have been written because layout returned null
        assertEquals("", out.getWritten());
    }

    @Test
    public void testAppendDoesNothingWhenAppenderNotStarted() {
        // deliberately do NOT call start()
        appender.doAppend("message");
        // No output stream should have been created, therefore no write happened
        assertNull(appender.getRecordingStream());
    }

    @Test
    public void testAppendHandlesIOExceptionGracefully() {
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        // Force the underlying stream to throw IOException on write
        appender.setForceWriteException(true);

        // The call must not propagate the exception; the appender simply logs an error.
        // We verify that the internal buffer is still empty.
        appender.doAppend("msg");
        RecordingSyslogOutputStream out = appender.getRecordingStream();
        assertEquals("", out.getWritten());
    }

    /** --------------------------------------------------------------------
     *  4.  facilityStringToint – normal and edge cases
     *  --------------------------------------------------------------------
     */

    @Test
    public void testFacilityStringTointValidValues() {
        assertEquals(SyslogConstants.LOG_KERN,    SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER,    SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_MAIL,    SyslogAppenderBase.facilityStringToint("MaIl"));
        assertEquals(SyslogConstants.LOG_LOCAL7,  SyslogAppenderBase.facilityStringToint("LOCAL7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringTointInvalidValueThrows() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    @Test(expected = NullPointerException.class)
    public void testFacilityStringTointNullThrowsNPE() {
        SyslogAppenderBase.facilityStringToint(null);
    }

    /** --------------------------------------------------------------------
     *  5.  stop() – resource cleanup
     *  --------------------------------------------------------------------
     */

    @Test
    public void testStopClosesSyslogOutputStream() throws Exception {
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        RecordingSyslogOutputStream out = appender.getRecordingStream();
        assertNotNull(out);

        // The concrete SyslogOutputStream does not expose a "closed" flag,
        // but we can verify that calling stop() does not raise an exception
        // and that subsequent writes fail (simulating a closed stream).
        appender.stop();

        // After stop, the appender should no longer be started
        assertFalse(appender.isStarted());

        // Attempting to write after stop should result in an IOException.
        try {
            out.write("test".getBytes());
            fail("Expected IOException because the stream should be closed");
        } catch (IOException expected) {
            // Expected path
        }
    }
}
