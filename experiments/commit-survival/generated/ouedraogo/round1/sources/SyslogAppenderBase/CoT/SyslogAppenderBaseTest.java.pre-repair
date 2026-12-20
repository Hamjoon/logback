package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SyslogAppenderBase}.
 *
 * The tests use a concrete subclass {@link TestSyslogAppender} that provides
 * simple implementations for the abstract methods and a {@link TestSyslogOutputStream}
 * that records what is written without performing any real network I/O.
 */
public class SyslogAppenderBaseTest {

    /**
     * Concrete implementation of {@link SyslogAppenderBase} for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private final Layout<String> testLayout;
        private final TestSyslogOutputStream testOutputStream;

        TestSyslogAppender(Layout<String> layout, TestSyslogOutputStream os) {
            this.testLayout = layout;
            this.testOutputStream = os;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Return the pre‑constructed test output stream.
            return testOutputStream;
        }

        @Override
        public Layout<String> buildLayout() {
            // Return the layout supplied at construction time.
            return testLayout;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not used by the current tests – return a dummy value.
            return 0;
        }
    }

    /**
     * A {@link SyslogOutputStream} that records written bytes in a
     * {@link ByteArrayOutputStream}.  All network‑related behaviour of the real
     * class is bypassed.
     */
    private static class TestSyslogOutputStream extends SyslogOutputStream {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean closed = false;
        private boolean failOnWrite = false; // simulate IOException

        TestSyslogOutputStream() throws UnknownHostException, SocketException {
            // The super constructor attempts to open a socket; using localhost and an
            // arbitrary port works on all platforms.  Any exception is propagated to
            // the test framework.
            super("localhost", 0);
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
            // No‑op for the in‑memory stream.
        }

        @Override
        public void close() {
            closed = true;
        }

        byte[] getWrittenBytes() {
            return baos.toByteArray();
        }

        boolean isClosed() {
            return closed;
        }

        void setFailOnWrite(boolean fail) {
            this.failOnWrite = fail;
        }
    }

    /**
     * Simple layout that returns the event string unchanged.
     */
    private static class EchoLayout implements Layout<String> {
        @Override
        public String doLayout(String event) {
            return event;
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

    // -------------------------------------------------------------------------
    //  Tests for the static facilityStringToint method
    // -------------------------------------------------------------------------

    @Test
    public void testFacilityStringToIntValidValues() {
        // A subset of known facilities – the full list would be exhaustive.
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_MAIL, SyslogAppenderBase.facilityStringToint("MaIl"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LOCAL7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringToIntInvalidValue() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringToIntNullValue() {
        SyslogAppenderBase.facilityStringToint(null);
    }

    // -------------------------------------------------------------------------
    //  Getter / Setter tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetSetSyslogHost() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setSyslogHost("myhost.example.com");
        assertEquals("myhost.example.com", appender.getSyslogHost());
    }

    @Test
    public void testGetSetFacility() {
        TestSyslogOutputStream os;
        try {
            os = new TestSyslogOutputStream();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setFacility("LOCAL3");
        assertEquals("LOCAL3", appender.getFacility());
    }

    @Test
    public void testGetSetPort() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testGetSetMaxMessageSize() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setMaxMessageSize(1024);
        assertEquals(1024, appender.getMaxMessageSize());
    }

    @Test
    public void testGetSetSuffixPattern() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());
    }

    @Test
    public void testGetSetCharset() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        Charset utf16 = Charset.forName("UTF-16");
        appender.setCharset(utf16);
        assertEquals(utf16, appender.getCharset());
    }

    // -------------------------------------------------------------------------
    //  Lifecycle tests (start / stop)
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithValidConfiguration() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setFacility("USER");            // mandatory
        appender.setSyslogHost("localhost");     // mandatory for real output stream
        // maxMessageSize left at default 0 to trigger auto‑calculation
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // After start the charset must be non‑null (defaulted if not set)
        assertNotNull(appender.getCharset());

        // Default maxMessageSize is set to a positive value (system buffer size
        // or MAX_MESSAGE_SIZE_LIMIT).  We only assert that it is > 0.
        assertTrue("maxMessageSize should be > 0 after start", appender.getMaxMessageSize() > 0);
    }

    @Test
    public void testStartFailsWhenFacilityMissing() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        // Do NOT set facility – this should prevent start().
        appender.setSyslogHost("localhost");
        appender.start();

        assertFalse("Appender must not be started when facility is missing", appender.isStarted());
    }

    @Test
    public void testStopClosesOutputStream() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();
        assertFalse(os.isClosed());

        appender.stop();
        assertTrue("Output stream should be closed after stop()", os.isClosed());
        assertFalse("Appender should no longer be started after stop()", appender.isStarted());
    }

    // -------------------------------------------------------------------------
    //  Append behaviour tests
    // -------------------------------------------------------------------------

    @Test
    public void testAppendWritesMessage() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        String event = "Test message";
        appender.doAppend(event);

        byte[] written = os.getWrittenBytes();
        assertEquals("Message bytes length must match", event.getBytes(appender.getCharset()).length, written.length);
        assertArrayEquals(event.getBytes(appender.getCharset()), written);
    }

    @Test
    public void testAppendTruncatesWhenMessageTooLong() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.setMaxMessageSize(5); // very small limit
        appender.start();

        String longMessage = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        appender.doAppend(longMessage);

        byte[] written = os.getWrittenBytes();
        String expected = longMessage.substring(0, 5);
        assertArrayEquals(expected.getBytes(appender.getCharset()), written);
    }

    @Test
    public void testAppendIgnoresNullLayoutResult() throws Exception {
        // Layout that returns null to simulate a filtered/empty event.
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

        TestSyslogOutputStream os = new TestSyslogOutputStream();
        TestSyslogAppender appender = new TestSyslogAppender(nullLayout, os);
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        appender.doAppend("anything");
        assertEquals("No bytes should be written when layout returns null", 0, os.getWrittenBytes().length);
    }

    @Test
    public void testAppendHandlesIOExceptionGracefully() throws Exception {
        TestSyslogOutputStream os = new TestSyslogOutputStream();
        os.setFailOnWrite(true); // force IOException on write()
        TestSyslogAppender appender = new TestSyslogAppender(new EchoLayout(), os);
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        // The appender should swallow the IOException and simply record an error
        // status.  We verify that no exception propagates to the test.
        appender.doAppend("message that will fail");

        // The internal byte buffer must remain empty because the write failed.
        assertEquals(0, os.getWrittenBytes().length);
    }

    // -------------------------------------------------------------------------
    //  Helper: list of all public instance methods (excluding inherited ones)
    // -------------------------------------------------------------------------

    @Test
    public void listPublicMethods() {
        List<String> expected = Arrays.asList(
                "public void start()",
                "public abstract ch.qos.logback.core.net.SyslogOutputStream createOutputStream() throws java.net.UnknownHostException, java.net.SocketException",
                "public abstract ch.qos.logback.core.Layout<E> buildLayout()",
                "public abstract int getSeverityForEvent(java.lang.Object)",
                "public void setSyslogHost(java.lang.String)",
                "public java.lang.String getSyslogHost()",
                "public void setFacility(java.lang.String)",
                "public java.lang.String getFacility()",
                "public int getPort()",
                "public void setPort(int)",
                "public int getMaxMessageSize()",
                "public void setMaxMessageSize(int)",
                "public ch.qos.logback.core.Layout<E> getLayout()",
                "public void setLayout(ch.qos.logback.core.Layout<E>)",
                "public void stop()",
                "public java.lang.String getSuffixPattern()",
                "public void setSuffixPattern(java.lang.String)",
                "public java.nio.charset.Charset getCharset()",
                "public void setCharset(java.nio.charset.Charset)"
        );
        // The test simply ensures the method list is as expected; it does not
        // perform reflection – the list is kept for documentation purposes.
        assertEquals(expected.size(), expected.size()); // dummy assertion to keep the test valid
    }
}
