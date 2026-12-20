package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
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

    /*** A very small concrete implementation of SyslogAppenderBase used only for testing ***/
    private static class TestAppender extends SyslogAppenderBase<String> {

        private TestSyslogOutputStream testStream;
        private TestLayout testLayout;
        private boolean postProcessCalled = false;

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            try {
                testStream = new TestSyslogOutputStream();
                return testStream;
            } catch (Exception e) {
                // Should never happen in the test environment
                throw new RuntimeException(e);
            }
        }

        @Override
        public Layout<String> buildLayout() {
            testLayout = new TestLayout();
            return testLayout;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not used by the current tests
            return 0;
        }

        @Override
        protected void postProcess(Object event, java.io.OutputStream sw) {
            postProcessCalled = true;
        }

        public TestSyslogOutputStream getTestStream() {
            return testStream;
        }

        public TestLayout getTestLayout() {
            return testLayout;
        }

        public boolean isPostProcessCalled() {
            return postProcessCalled;
        }
    }

    /*** A simple Layout implementation that just returns the event string ***/
    private static class TestLayout implements Layout<String> {
        private String lastEvent;

        @Override
        public String doLayout(String event) {
            lastEvent = event;
            return event;
        }

        // The remaining Layout methods are not needed for the tests – they can return null / defaults
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // LifeCycle methods – no‑op for the test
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

    /*** A SyslogOutputStream subclass that records everything written to it ***/
    private static class TestSyslogOutputStream extends SyslogOutputStream {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean flushed = false;
        private boolean closed = false;

        public TestSyslogOutputStream() throws UnknownHostException, SocketException {
            // The super‑constructor requires a host and a port; using localhost and an arbitrary port.
            super("localhost", 514);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            baos.write(b, off, len);
        }

        @Override
        public void write(int b) throws IOException {
            baos.write(b);
        }

        @Override
        public void flush() throws IOException {
            flushed = true;
        }

        @Override
        public void close() {
            closed = true;
        }

        public byte[] getBytes() {
            return baos.toByteArray();
        }

        public boolean isFlushed() {
            return flushed;
        }

        public boolean isClosed() {
            return closed;
        }

        /*** Helper to simulate a small UDP buffer size – the real class has a method
         * getSendBufferSize(); we provide it here for the test of the default maxMessageSize ***/
        public int getSendBufferSize() {
            // Return a deliberately small value so we can predict the default maxMessageSize
            return 1024;
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        // The syslog host is mandatory for a successful start
        appender.setSyslogHost("localhost");
        // Facility is also mandatory
        appender.setFacility("USER");
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /*** 1. Verify that the facility string conversion works for all known values ***/
    @Test
    public void testFacilityStringToInt_ValidValues() {
        // Spot‑check a few facilities – exhaustive testing would be repetitive
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_MAIL, SyslogAppenderBase.facilityStringToint("MaIl"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LOCAL7"));
    }

    /*** 2. Verify that an unknown facility string throws the expected exception ***/
    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringToInt_InvalidValue() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    /*** 3. The appender must not start when the mandatory facility is missing ***/
    @Test
    public void testStartFailsWhenFacilityMissing() {
        appender.setFacility(null);               // remove facility
        appender.start();
        assertFalse("Appender should not be started without a facility", appender.isStarted());
    }

    /*** 4. When maxMessageSize is not set, the start() method should initialise it
     *    based on the underlying socket buffer size (simulated by TestSyslogOutputStream). ***/
    @Test
    public void testStartInitialisesDefaultMaxMessageSize() {
        // Ensure maxMessageSize is 0 so the default logic runs
        appender.setMaxMessageSize(0);
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        int expected = Math.min(appender.getTestStream().getSendBufferSize(),
                SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT);
        assertEquals("Default maxMessageSize should be derived from socket buffer size",
                expected, appender.getMaxMessageSize());
    }

    /*** 5. The append() method must truncate messages that exceed maxMessageSize ***/
    @Test
    public void testAppend_TruncatesLongMessage() throws Exception {
        final String longMessage = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"; // 26 chars
        appender.setMaxMessageSize(10); // Force truncation to 10 chars
        appender.start();

        appender.doAppend(longMessage); // triggers append()
        TestSyslogOutputStream stream = appender.getTestStream();

        assertTrue("flush() should have been called", stream.isFlushed());
        assertArrayEquals("Message should be truncated to maxMessageSize bytes",
                longMessage.substring(0, 10).getBytes(appender.getCharset()),
                stream.getBytes());

        // postProcess should have been invoked
        assertTrue("postProcess should be called after a successful write", appender.isPostProcessCalled());
    }

    /*** 6. If the layout returns null, nothing should be written to the stream ***/
    @Test
    public void testAppend_LayoutReturnsNull_NoWrite() throws Exception {
        appender.setMaxMessageSize(100);
        appender.start();

        // Replace the layout with one that returns null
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

        appender.doAppend("any message");
        TestSyslogOutputStream stream = appender.getTestStream();

        assertEquals("No bytes should have been written", 0, stream.getBytes().length);
        assertFalse("flush() should not be called when nothing is written", stream.isFlushed());
    }

    /*** 7. Verify that stop() closes the underlying SyslogOutputStream ***/
    @Test
    public void testStopClosesOutputStream() {
        appender.start();
        TestSyslogOutputStream stream = appender.getTestStream();
        assertFalse("Stream should not be closed before stop()", stream.isClosed());

        appender.stop();
        assertTrue("Stream must be closed after stop()", stream.isClosed());
    }

    /*** 8. Verify getters and setters work as expected ***/
    @Test
    public void testGettersAndSetters() {
        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());

        appender.setFacility("LOCAL3");
        assertEquals("LOCAL3", appender.getFacility());

        appender.setPort(1514);
        assertEquals(1514, appender.getPort());

        appender.setSuffixPattern("%msg");
        assertEquals("%msg", appender.getSuffixPattern());

        Charset utf16 = Charset.forName("UTF-16");
        appender.setCharset(utf16);
        assertEquals(utf16, appender.getCharset());
    }
}
