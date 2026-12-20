package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SyslogAppenderBaseTest {

    /* --------------------------------------------------------------------- *
     * Helper classes                                                       *
     * --------------------------------------------------------------------- */

    /**
     * Minimal Layout implementation that simply returns the event string.
     */
    private static class SimpleLayout extends ContextAwareBase implements Layout<String> {

        private boolean started = false;

        @Override
        public String doLayout(String event) {
            return event;
        }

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

        // The remaining Layout methods are not used by the tests – return null / defaults.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /**
     * Testable SyslogOutputStream that records written bytes and allows a
     * configurable send‑buffer size.
     */
    private static class TestSyslogOutputStream extends SyslogOutputStream {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private final int sendBufferSize;

        public TestSyslogOutputStream(String host, int port) throws UnknownHostException, SocketException {
            this(host, port, 1024);
        }

        public TestSyslogOutputStream(String host, int port, int sendBufferSize)
                throws UnknownHostException, SocketException {
            super(host, port);
            this.sendBufferSize = sendBufferSize;
        }

        public int getSendBufferSize() {
            return sendBufferSize;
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
            // no‑op for test
        }

        public byte[] getWrittenBytes() {
            return baos.toByteArray();
        }
    }

    /**
     * Concrete implementation of the abstract SyslogAppenderBase used for
     * exercising the base class logic.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        final List<String> errors = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> infos = new ArrayList<>();

        // configurable buffer size for the fake output stream
        private int fakeSendBufferSize = 1024;

        public void setFakeSendBufferSize(int size) {
            this.fakeSendBufferSize = size;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // use localhost – no real network traffic is generated
            return new TestSyslogOutputStream(syslogHost != null ? syslogHost : "localhost",
                    port, fakeSendBufferSize);
        }

        @Override
        public Layout<String> buildLayout() {
            return new SimpleLayout();
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0; // not relevant for the tests
        }

        /* ----------------------------------------------------------------- *
         * Overridden status‑recording methods                               *
         * ----------------------------------------------------------------- */

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warns.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     * Tests for the start() method                                           *
     * --------------------------------------------------------------------- */

    @Test
    public void startFailsWhenFacilityMissing() {
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setSyslogHost("localhost"); // host is set, facility is not
        appender.start();

        assertFalse("Appender should not be started", appender.isStarted());
        assertTrue("Error about missing facility expected",
                appender.errors.stream().anyMatch(m -> m.contains("Facility option is mandatory")));
    }

    @Test
    public void startInitialisesDefaultCharsetWhenNoneProvided() {
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        assertTrue(appender.isStarted());
        assertEquals(Charset.defaultCharset(), appender.getCharset());
    }

    @Test
    public void startUsesSystemDatagramSizeWhenMaxMessageSizeZero() throws Exception {
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.setMaxMessageSize(0);
        appender.setFakeSendBufferSize(2048);
        appender.start();

        assertTrue(appender.isStarted());
        assertEquals(2048, appender.getMaxMessageSize());
        assertTrue(appender.infos.stream().anyMatch(m -> m.contains("Defaulting maxMessageSize")));
    }

    @Test
    public void startWarnsWhenMaxMessageSizeExceedsDatagramSize() throws Exception {
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.setMaxMessageSize(5000);
        appender.setFakeSendBufferSize(1024); // smaller than maxMessageSize
        appender.start();

        assertTrue(appender.isStarted());
        assertTrue(appender.warns.stream()
                .anyMatch(m -> m.contains("maxMessageSize of [5000] is larger than the system defined datagram size")));
    }

    /* --------------------------------------------------------------------- *
     * Tests for the append() method                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void appendWritesTruncatedMessageWhenTooLong() throws Exception {
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.setMaxMessageSize(10);
        appender.setFakeSendBufferSize(1024);
        appender.start();

        // layout simply returns the event string
        String longMessage = "0123456789ABCDEFGHIJ";
        appender.doAppend(longMessage); // triggers append()

        TestSyslogOutputStream tos = (TestSyslogOutputStream) appender.sos;
        byte[] written = tos.getWrittenBytes();
        String writtenStr = new String(written, appender.getCharset());

        assertEquals("Message should be truncated to 10 chars", "0123456789", writtenStr);
    }

    @Test
    public void appendDoesNothingWhenLayoutReturnsNull() throws Exception {
        TestSyslogAppender appender = new TestSyslogAppender() {
            @Override
            public Layout<String> buildLayout() {
                return new Layout<String>() {
                    @Override public String doLayout(String event) { return null; }
                    @Override public void start() {}
                    @Override public void stop() {}
                    @Override public boolean isStarted() { return true; }
                    @Override public String getFileHeader() { return null; }
                    @Override public String getPresentationHeader() { return null; }
                    @Override public String getPresentationFooter() { return null; }
                    @Override public String getFileFooter() { return null; }
                    @Override public String getContentType() { return null; }
                };
            }
        };
        appender.setFacility("USER");
        appender.setSyslogHost("localhost");
        appender.start();

        appender.doAppend("any message");
        TestSyslogOutputStream tos = (TestSyslogOutputStream) appender.sos;
        assertEquals("No bytes should have been written", 0, tos.getWrittenBytes().length);
    }

    @Test
    public void appendDoesNothingWhenAppenderNotStarted() throws Exception {
        TestSyslogAppender appender = new TestSyslogAppender();
        // deliberately do NOT call start()
        appender.doAppend("message");
        // sos is still null – verify no NPE and no write attempt
        assertNull("SyslogOutputStream should remain null when not started", appender.sos);
    }

    /* --------------------------------------------------------------------- *
     * Tests for facilityStringToint()                                        *
     * --------------------------------------------------------------------- */

    @Test
    public void facilityStringToIntMapsKnownValues() {
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("local7"));
        assertEquals(SyslogConstants.LOG_AUTHPRIV, SyslogAppenderBase.facilityStringToint("AUTHPRIV"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void facilityStringToIntRejectsUnknownValue() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    /* --------------------------------------------------------------------- *
     * Simple getter / setter verification                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void gettersAndSettersWorkAsExpected() {
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());

        appender.setFacility("DAEMON");
        assertEquals("DAEMON", appender.getFacility());

        appender.setPort(12345);
        assertEquals(12345, appender.getPort());

        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());

        Charset utf16 = Charset.forName("UTF-16");
        appender.setCharset(utf16);
        assertEquals(utf16, appender.getCharset());
    }
}
