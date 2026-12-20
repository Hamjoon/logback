/*****************************************************************************************
 * JUnit4 test suite for {@link SyslogAppenderBase}.                                    *
 * The tests cover start‑up logic, facility string conversion, getters / setters,   *
 * layout handling, message truncation, error handling and status reporting.          *
 *****************************************************************************************/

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
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Concrete test implementation of {@link SyslogAppenderBase}.  It supplies a
 * deterministic {@link Layout} and a {@link SyslogOutputStream} that records the
 * data written to it.
 */
class TestSyslogAppender extends SyslogAppenderBase<String> {

    /** the layout used by the appender (injected by the test) */
    private final TestLayout layoutImpl;

    /** the output stream used by the appender (injected by the test) */
    private final TestSyslogOutputStream outputStreamImpl;

    TestSyslogAppender(TestLayout layout, TestSyslogOutputStream sos) {
        this.layoutImpl = layout;
        this.outputStreamImpl = sos;
    }

    @Override
    public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
        // Return the pre‑created test stream – no network activity.
        return outputStreamImpl;
    }

    @Override
    public Layout<String> buildLayout() {
        // The test provides its own layout, but the base class may call this method
        // if the layout field is null.  We simply return the supplied instance.
        return layoutImpl;
    }

    @Override
    public int getSeverityForEvent(Object eventObject) {
        // Not used by the current test suite.
        return 0;
    }

    /** Expose the captured bytes for assertions. */
    byte[] getWrittenBytes() {
        return outputStreamImpl.getWrittenBytes();
    }

    /** Reset the captured bytes between test cases. */
    void resetWrittenBytes() {
        outputStreamImpl.reset();
    }
}

/**
 * Minimal {@link Layout} implementation used by the tests.  It simply returns a
 * configurable string from {@link #doLayout(Object)} and implements the required
 * {@link ContextAwareBase} methods with no‑op behaviour.
 */
class TestLayout extends ContextAwareBase implements Layout<String> {

    private String messageToReturn = "";

    /** Set the string that {@link #doLayout(Object)} should return. */
    void setMessage(String msg) {
        this.messageToReturn = msg;
    }

    @Override
    public String doLayout(String event) {
        return messageToReturn;
    }

    // -------------------------------------------------------------------------
    // The remaining Layout contract methods are not needed for the tests.
    // They are implemented as no‑ops or return null.
    // -------------------------------------------------------------------------

    @Override public void start() {}
    @Override public void stop() {}
    @Override public String getFileHeader() { return null; }
    @Override public String getPresentationHeader() { return null; }
    @Override public String getPresentationFooter() { return null; }
    @Override public String getFileFooter() { return null; }
    @Override public String getContentType() { return null; }
}

/**
 * A {@link SyslogOutputStream} subclass that records everything written to it.
 * It also allows the test to control the value returned by {@code getSendBufferSize()}
 * (a method present in the real Logback implementation but omitted from the
 * simplified API description).
 */
class TestSyslogOutputStream extends SyslogOutputStream {

    /** Byte buffer that stores the data written via {@code write(...)} */
    private byte[] written = new byte[0];

    /** Size that the mocked datagram socket reports. */
    private final int sendBufferSize;

    /** Flag that forces an {@link IOException} on the next write. */
    private boolean failNextWrite = false;

    TestSyslogOutputStream(String host, int port, int sendBufferSize)
            throws UnknownHostException, SocketException {
        super(host, port);
        this.sendBufferSize = sendBufferSize;
    }

    /** Simulate the real {@code getSendBufferSize()} method. */
    public int getSendBufferSize() {
        return sendBufferSize;
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        if (failNextWrite) {
            failNextWrite = false; // only fail once per test case
            throw new IOException("simulated write failure");
        }
        byte[] copy = new byte[len];
        System.arraycopy(b, off, copy, 0, len);
        // simply replace the previous content – the tests only care about the last write.
        written = copy;
    }

    @Override
    public void write(int b) throws IOException {
        // Not used by the appender; delegate to the array version for completeness.
        write(new byte[]{(byte) b}, 0, 1);
    }

    @Override
    public void flush() throws IOException {
        // No‑op for the test.
    }

    @Override
    public void close() {
        // No‑op for the test.
    }

    /** Return the data that was written (or an empty array if nothing was written). */
    byte[] getWrittenBytes() {
        return written;
    }

    /** Reset the internal buffer – useful between separate test methods. */
    void reset() {
        written = new byte[0];
    }

    /** Instruct the stream to throw an IOException on the next write. */
    void failNextWrite() {
        this.failNextWrite = true;
    }
}

/**
 * The actual JUnit4 test class.
 */
public class SyslogAppenderBaseTest {

    private static final String HOST = "localhost";
    private static final int PORT = SyslogConstants.SYSLOG_PORT;

    private TestLayout layout;
    private TestSyslogOutputStream sos;
    private TestSyslogAppender appender;

    /**
     * Helper that creates a fresh appender for each test method.
     */
    @Before
    public void setUp() throws Exception {
        layout = new TestLayout();
        // give the stream a reasonably large send‑buffer size – individual tests can
        // change it later if needed.
        sos = new TestSyslogOutputStream(HOST, PORT, 5000);
        appender = new TestSyslogAppender(layout, sos);
        // provide the mandatory configuration that is common to most tests
        appender.setFacility("USER");
        appender.setSyslogHost(HOST);
    }

    // -------------------------------------------------------------------------
    //  Facility string conversion tests
    // -------------------------------------------------------------------------

    @Test
    public void facilityStringToInt_validValues() {
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LOCAL7"));
        assertEquals(SyslogConstants.LOG_MAIL, SyslogAppenderBase.facilityStringToint("MaIl"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void facilityStringToInt_invalidValue() {
        SyslogAppenderBase.facilityStringToint("INVALID_FACILITY");
    }

    // -------------------------------------------------------------------------
    //  Start‑up behaviour tests
    // -------------------------------------------------------------------------

    @Test
    public void start_missingFacility_addsErrorAndDoesNotStart() {
        appender.setFacility(null); // mandatory option omitted
        appender.start();

        assertFalse("Appender must not be started when facility is missing", appender.isStarted());

        List<Status> errors = appender.getStatusManager().getCopyOfStatusList();
        assertThat(errors, hasItem(hasProperty("level", equalTo(Status.ERROR))));
        assertThat(errors, hasItem(hasProperty("message", containsString("The Facility option is mandatory"))));
    }

    @Test
    public void start_defaultsMaxMessageSize_whenZero() {
        // maxMessageSize is 0 by default – we expect the appender to pick the
        // value returned by the mock output stream (5000 in this test).
        appender.setMaxMessageSize(0);
        appender.start();

        assertTrue(appender.isStarted());
        assertEquals(5000, appender.getMaxMessageSize());

        List<Status> infos = appender.getStatusManager().getCopyOfStatusList();
        assertThat(infos, hasItem(hasProperty("level", equalTo(Status.INFO))));
        assertThat(infos, hasItem(hasProperty("message", containsString("Defaulting maxMessageSize"))));
    }

    @Test
    public void start_warnsWhenMaxMessageSizeExceedsDatagramSize() {
        // Force a maxMessageSize larger than the mocked datagram size (5000)
        appender.setMaxMessageSize(6000);
        appender.start();

        assertTrue(appender.isStarted());
        List<Status> warns = appender.getStatusManager().getCopyOfStatusList();
        assertThat(warns, hasItem(hasProperty("level", equalTo(Status.WARN))));
        assertThat(warns, hasItem(hasProperty("message", containsString("maxMessageSize of [6000] is larger than the system defined datagram size"))));
    }

    // -------------------------------------------------------------------------
    //  Append / message handling tests
    // -------------------------------------------------------------------------

    @Test
    public void append_writesMessageAndFlushes() {
        layout.setMessage("Hello Syslog");
        appender.setMaxMessageSize(1000); // larger than message length
        appender.start();

        appender.doAppend("ignored-event");
        byte[] written = appender.getWrittenBytes();

        assertArrayEquals("Hello Syslog".getBytes(appender.getCharset()), written);
    }

    @Test
    public void append_truncatesMessageWhenTooLong() {
        // Message longer than maxMessageSize (10 characters)
        layout.setMessage("1234567890ABCDEFGHIJ");
        appender.setMaxMessageSize(10);
        appender.start();

        appender.doAppend("any");
        byte[] written = appender.getWrittenBytes();

        assertArrayEquals("1234567890".getBytes(appender.getCharset()), written);
    }

    @Test
    public void append_nullLayoutResult_isIgnored() {
        layout.setMessage(null); // simulate a layout that returns null
        appender.setMaxMessageSize(100);
        appender.start();

        appender.doAppend("event");
        assertEquals(0, appender.getWrittenBytes().length);
    }

    @Test
    public void append_ioException_isReportedAsError() {
        layout.setMessage("Will fail");
        sos.failNextWrite(); // cause the next write to throw IOException
        appender.setMaxMessageSize(1000);
        appender.start();

        appender.doAppend("event");

        List<Status> errors = appender.getStatusManager().getCopyOfStatusList();
        assertThat(errors, hasItem(hasProperty("level", equalTo(Status.ERROR))));
        assertThat(errors, hasItem(hasProperty("message", containsString("Failed to send diagram to"))));
    }

    // -------------------------------------------------------------------------
    //  Getter / Setter tests
    // -------------------------------------------------------------------------

    @Test
    public void syslogHostGetterSetterWork() {
        appender.setSyslogHost("myhost.example.com");
        assertEquals("myhost.example.com", appender.getSyslogHost());
    }

    @Test
    public void facilityGetterSetterWork() {
        appender.setFacility("LOCAL3");
        assertEquals("LOCAL3", appender.getFacility());
    }

    @Test
    public void portGetterSetterWork() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void suffixPatternGetterSetterWork() {
        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());
    }

    @Test
    public void charsetGetterSetterWork() {
        Charset utf16 = Charset.forName("UTF-16");
        appender.setCharset(utf16);
        assertEquals(utf16, appender.getCharset());
    }

    @Test
    public void setLayoutAddsWarning() {
        // The appender should reject direct layout injection and emit a warning.
        Layout<String> dummy = new TestLayout();
        appender.setLayout(dummy);

        List<Status> warns = appender.getStatusManager().getCopyOfStatusList();
        assertThat(warns, hasItem(hasProperty("level", equalTo(Status.WARN))));
        assertThat(warns, hasItem(hasProperty("message", containsString(SyslogAppenderBase.SYSLOG_LAYOUT_URL))));
    }

    // -------------------------------------------------------------------------
    //  Life‑cycle stop test
    // -------------------------------------------------------------------------

    @Test
    public void stop_closesOutputStream() throws Exception {
        appender.start();
        // The test stream does not expose a closed flag, but we can verify that
        // calling stop does not throw and that the appender reports stopped.
        appender.stop();
        assertFalse(appender.isStarted());
    }
}
