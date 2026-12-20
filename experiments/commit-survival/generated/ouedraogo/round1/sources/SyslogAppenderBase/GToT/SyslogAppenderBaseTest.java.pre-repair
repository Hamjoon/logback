package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.List;

import static org.junit.Assert.*;

public class SyslogAppenderBaseTest {

    /**
     * A very small concrete implementation of {@link SyslogAppenderBase}
     * that uses a {@link CapturingSyslogOutputStream} to avoid real network traffic.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private final CapturingSyslogOutputStream capturingStream;
        private final SimpleLayout layout = new SimpleLayout();
        private final StringBuilder errorLog = new StringBuilder();

        TestSyslogAppender(CapturingSyslogOutputStream stream) {
            this.capturingStream = stream;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // ignore the host/port – we already have a pre‑configured stream
            return capturingStream;
        }

        @Override
        public Layout<String> buildLayout() {
            return layout;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0; // not used in these tests
        }

        /** expose the captured error messages for verification */
        public String getCapturedErrors() {
            return errorLog.toString();
        }

        @Override
        public void addError(String msg, Throwable ex) {
            super.addError(msg, ex);
            errorLog.append(msg).append("|");
        }

        @Override
        public void addError(String msg) {
            super.addError(msg);
            errorLog.append(msg).append("|");
        }
    }

    /**
     * A {@link Layout} that simply returns the event's {@code toString()} value.
     */
    private static class SimpleLayout implements Layout<String> {

        @Override
        public String doLayout(String event) {
            return event;
        }

        // The remaining Layout methods are not used in the tests.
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
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * A {@link SyslogOutputStream} that captures everything written to it
     * in a {@link ByteArrayOutputStream} instead of sending it over the network.
     * It also provides a configurable {@code sendBufferSize}.
     */
    private static class CapturingSyslogOutputStream extends SyslogOutputStream {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private final int sendBufferSize;
        private boolean closed = false;
        private boolean failOnWrite = false; // used to simulate IOException

        CapturingSyslogOutputStream(int sendBufferSize) throws UnknownHostException, SocketException {
            super("localhost", 514);
            this.sendBufferSize = sendBufferSize;
        }

        /** make the stream throw an {@link IOException} on write */
        void setFailOnWrite(boolean fail) {
            this.failOnWrite = fail;
        }

        /** expose the data that has been written */
        byte[] getWrittenBytes() {
            return baos.toByteArray();
        }

        /** expose whether close() has been called */
        boolean isClosed() {
            return closed;
        }

        /** mimic the undocumented getSendBufferSize() used by SyslogAppenderBase */
        public int getSendBufferSize() {
            return sendBufferSize;
        }

        @Override
        public void write(int b) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced failure");
            }
            baos.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced failure");
            }
            baos.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            // nothing to do – data is already in memory
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    private CapturingSyslogOutputStream stream;
    private TestSyslogAppender appender;

    @Before
    public void setUp() throws Exception {
        stream = new CapturingSyslogOutputStream(1024);
        appender = new TestSyslogAppender(stream);
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* ---------------------------------------------------------
     *  Simple getter / setter tests
     * --------------------------------------------------------- */

    @Test
    public void testSyslogHostGetterSetter() {
        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());
    }

    @Test
    public void testFacilityGetterSetter() {
        appender.setFacility("  USER  ");
        assertEquals("USER", appender.getFacility().trim());
    }

    @Test
    public void testPortGetterSetter() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testMaxMessageSizeGetterSetter() {
        appender.setMaxMessageSize(777);
        assertEquals(777, appender.getMaxMessageSize());
    }

    @Test
    public void testSuffixPatternGetterSetter() {
        appender.setSuffixPattern("%msg");
        assertEquals("%msg", appender.getSuffixPattern());
    }

    @Test
    public void testCharsetGetterSetter() {
        Charset cs = Charset.forName("UTF-8");
        appender.setCharset(cs);
        assertEquals(cs, appender.getCharset());
    }

    @Test
    public void testSetLayoutWarnsAndDoesNotReplaceLayout() {
        Layout<String> dummy = new SimpleLayout();
        appender.setLayout(dummy); // should only add a warning, layout stays null
        assertNull(appender.getLayout());
    }

    /* ---------------------------------------------------------
     *  facilityStringToint tests (valid and invalid values)
     * --------------------------------------------------------- */

    @Test
    public void testFacilityStringTointValidValues() {
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LOCAL7"));
        assertEquals(SyslogConstants.LOG_DAEMON, SyslogAppenderBase.facilityStringToint("Daemon"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringTointInvalidValue() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    /* ---------------------------------------------------------
     *  start() edge‑case tests
     * --------------------------------------------------------- */

    @Test
    public void testStartFailsWhenFacilityIsMissing() {
        // facilityStr is null by default
        appender.start();
        assertFalse("Appender should not be started when facility is missing", appender.isStarted());
    }

    @Test
    public void testStartInitialisesCharsetAndDefaultMaxMessageSize() {
        appender.setFacility("USER"); // make start succeed
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // charset should be defaulted when null
        assertNotNull(appender.getCharset());

        // maxMessageSize should be set to a positive value (defaulting logic)
        assertTrue("maxMessageSize should have been defaulted", appender.getMaxMessageSize() > 0);
    }

    @Test
    public void testStartKeepsUserDefinedMaxMessageSizeEvenIfLargerThanDatagramSize() {
        appender.setFacility("USER");
        appender.setMaxMessageSize(20000); // arbitrary large value
        appender.start();

        // The value we set must be retained (the code only warns, does not change it)
        assertEquals(20000, appender.getMaxMessageSize());
    }

    /* ---------------------------------------------------------
     *  append() behaviour tests
     * --------------------------------------------------------- */

    @Test
    public void testAppendDoesNothingWhenAppenderNotStarted() {
        // appender not started on purpose
        appender.doAppend("message");
        assertEquals(0, stream.getWrittenBytes().length);
    }

    @Test
    public void testAppendWritesMessageWhenWithinMaxSize() throws Exception {
        appender.setFacility("USER");
        appender.setMaxMessageSize(100);
        appender.start();

        appender.doAppend("short");
        assertArrayEquals("short".getBytes(appender.getCharset()), stream.getWrittenBytes());
    }

    @Test
    public void testAppendTruncatesMessageWhenLongerThanMaxMessageSize() throws Exception {
        appender.setFacility("USER");
        appender.setMaxMessageSize(5);
        appender.start();

        appender.doAppend("1234567890"); // 10 chars
        byte[] expected = "12345".getBytes(appender.getCharset());
        assertArrayEquals(expected, stream.getWrittenBytes());
    }

    @Test
    public void testAppendIgnoresNullLayoutResult() throws Exception {
        // Layout that returns null
        appender = new TestSyslogAppender(stream) {
            @Override
            public Layout<String> buildLayout() {
                return new Layout<String>() {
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
            }
        };
        appender.setFacility("USER");
        appender.start();

        appender.doAppend("any");
        assertEquals(0, stream.getWrittenBytes().length);
    }

    @Test
    public void testAppendHandlesIOExceptionGracefully() throws Exception {
        // stream that throws on write
        stream.setFailOnWrite(true);
        appender.setFacility("USER");
        appender.start();

        appender.doAppend("will fail");
        // error message should have been captured via overridden addError()
        assertTrue(appender.getCapturedErrors().contains("Failed to send diagram"));
    }

    /* ---------------------------------------------------------
     *  stop() test – ensures the underlying stream is closed
     * --------------------------------------------------------- */

    @Test
    public void testStopClosesSyslogOutputStream() {
        appender.setFacility("USER");
        appender.start();
        assertFalse("stream should be open before stop()", stream.isClosed());

        appender.stop();
        assertTrue("stream must be closed after stop()", stream.isClosed());
    }

    /* ---------------------------------------------------------
     *  Additional sanity test for getLayout()
     * --------------------------------------------------------- */

    @Test
    public void testGetLayoutAfterStart() {
        appender.setFacility("USER");
        appender.start();
        assertNotNull("Layout should be built during start()", appender.getLayout());
    }
}
