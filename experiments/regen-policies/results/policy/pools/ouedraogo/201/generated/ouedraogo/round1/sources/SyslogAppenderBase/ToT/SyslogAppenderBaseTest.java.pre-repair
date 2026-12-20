package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SyslogAppenderBaseTest {

    /**
     * Concrete test implementation of the abstract SyslogAppenderBase.
     * It captures status messages (error / warn / info) and allows injection of a
     * mocked {@link SyslogOutputStream}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        // Captured status messages
        final List<String> errorMessages = new ArrayList<>();
        final List<String> warnMessages = new ArrayList<>();
        final List<String> infoMessages = new ArrayList<>();

        // Mocked output stream (injected from the test)
        SyslogOutputStream mockedSos;

        // Capture post‑process calls
        final List<Object> postProcessedEvents = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " - " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnMessages.add(msg + " - " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " - " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // The test will set the mock before calling start()
            return mockedSos;
        }

        @Override
        public Layout<String> buildLayout() {
            // Simple layout that just returns the event string itself
            Layout<String> layout = mock(Layout.class);
            when(layout.doLayout(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
            return layout;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0; // not relevant for the tests
        }

        @Override
        protected void postProcess(Object event, OutputStream sw) {
            postProcessedEvents.add(event);
        }
    }

    private TestSyslogAppender appender;
    private SyslogOutputStream mockSos;

    @Before
    public void setUp() {
        appender = new TestSyslogAppender();
        mockSos = mock(SyslogOutputStream.class);
        appender.mockedSos = mockSos;
    }

    /* --------------------------------------------------------------
     *  Tests for the static facilityStringToint conversion method
     * -------------------------------------------------------------- */
    @Test
    public void testFacilityStringToint_KnownValues() {
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("local7"));
        assertEquals(SyslogConstants.LOG_DAEMON, SyslogAppenderBase.facilityStringToint(" DaEmOn "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFacilityStringToint_UnknownValueThrows() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    /* --------------------------------------------------------------
     *  Tests for the start() lifecycle method
     * -------------------------------------------------------------- */
    @Test
    public void testStart_WithValidConfiguration_InitialisesEverything() throws Exception {
        // configure mandatory fields
        appender.setFacility("USER");
        when(mockSos.getSendBufferSize()).thenReturn(2048);

        // maxMessageSize left at default (0) – should be set to the system datagram size
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertEquals(2048, appender.getMaxMessageSize());
        assertTrue("Info about default maxMessageSize must be recorded",
                appender.infoMessages.stream().anyMatch(m -> m.contains("Defaulting maxMessageSize")));
        assertNotNull("Charset should be defaulted when not set", appender.getCharset());
    }

    @Test
    public void testStart_MissingFacility_LogsErrorAndDoesNotStart() throws Exception {
        // Facility is not set → error expected
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();

        assertFalse("Appender must not be started when facility is missing", appender.isStarted());
        assertTrue("Error about missing facility must be recorded",
                appender.errorMessages.stream().anyMatch(m -> m.contains("The Facility option is mandatory")));
    }

    @Test
    public void testStart_MaxMessageSizeLargerThanDatagram_LogsWarning() throws Exception {
        appender.setFacility("LOCAL0");
        appender.setMaxMessageSize(5000);
        when(mockSos.getSendBufferSize()).thenReturn(1024);

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertEquals(5000, appender.getMaxMessageSize());
        assertTrue("Warning about maxMessageSize larger than system size must be recorded",
                appender.warnMessages.stream().anyMatch(m -> m.contains("maxMessageSize of [5000]")));
    }

    @Test
    public void testStart_CharsetDefaultsToSystemWhenNull() throws Exception {
        appender.setFacility("MAIL");
        when(mockSos.getSendBufferSize()).thenReturn(1500);
        appender.start();

        assertEquals(Charset.defaultCharset(), appender.getCharset());
    }

    /* --------------------------------------------------------------
     *  Tests for the append() method
     * -------------------------------------------------------------- */
    @Test
    public void testAppend_NotStarted_NoInteraction() throws IOException {
        // appender deliberately NOT started
        appender.append("any message");

        verifyNoInteractions(mockSos);
    }

    @Test
    public void testAppend_LayoutReturnsNull_MessageIgnored() throws Exception {
        appender.setFacility("USER");
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();

        // replace layout with one that returns null
        Layout<String> nullLayout = mock(Layout.class);
        when(nullLayout.doLayout(anyString())).thenReturn(null);
        appender.layout = nullLayout;

        appender.append("msg");
        verifyNoMoreInteractions(mockSos);
    }

    @Test
    public void testAppend_MessageLongerThanMaxMessageSize_IsTruncated() throws Exception {
        appender.setFacility("USER");
        appender.setMaxMessageSize(5);
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();

        appender.append("ABCDEFGHIJ"); // 10 chars

        // Verify that only first 5 bytes are written
        InOrder inOrder = inOrder(mockSos);
        inOrder.verify(mockSos).write(eq("ABCDE".getBytes(appender.getCharset())));
        inOrder.verify(mockSos).flush();
        // postProcess should have been called with the original event
        assertEquals(1, appender.postProcessedEvents.size());
        assertEquals("ABCDEFGHIJ", appender.postProcessedEvents.get(0));
    }

    @Test
    public void testAppend_IOExceptionDuringWrite_LogsError() throws Exception {
        appender.setFacility("LOCAL3");
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();

        doThrow(new IOException("boom")).when(mockSos).write(any(byte[].class));

        appender.append("test message");

        assertTrue("Error about failed send must be recorded",
                appender.errorMessages.stream().anyMatch(m -> m.contains("Failed to send diagram")));
    }

    /* --------------------------------------------------------------
     *  Tests for getters / setters and other small behaviours
     * -------------------------------------------------------------- */
    @Test
    public void testSyslogHostGetterSetter() {
        appender.setSyslogHost("myhost.example.com");
        assertEquals("myhost.example.com", appender.getSyslogHost());
    }

    @Test
    public void testFacilityGetterSetterTrimsInput() {
        appender.setFacility("  LOCAL5  ");
        assertEquals("LOCAL5", appender.getFacility());
    }

    @Test
    public void testPortGetterSetter() {
        appender.setPort(9999);
        assertEquals(9999, appender.getPort());
    }

    @Test
    public void testMaxMessageSizeGetterSetter() {
        appender.setMaxMessageSize(12345);
        assertEquals(12345, appender.getMaxMessageSize());
    }

    @Test
    public void testSuffixPatternGetterSetter() {
        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());
    }

    @Test
    public void testCharsetGetterSetter() {
        Charset utf16 = Charset.forName("UTF-16");
        appender.setCharset(utf16);
        assertEquals(utf16, appender.getCharset());
    }

    @Test
    public void testSetLayoutLogsWarningAndDoesNotChangeLayout() {
        Layout<String> originalLayout = mock(Layout.class);
        appender.layout = originalLayout;

        appender.setLayout(mock(Layout.class));

        assertTrue("A warning must be recorded when setLayout is called",
                appender.warnMessages.stream().anyMatch(m -> m.contains("cannot be set directly")));
        assertSame("Layout instance must remain unchanged", originalLayout, appender.getLayout());
    }

    @Test
    public void testStop_ClosesOutputStream() {
        appender.setFacility("USER");
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        appender.start();

        appender.stop();

        verify(mockSos).close();
        assertFalse("Appender must be stopped after stop()", appender.isStarted());
    }
}
