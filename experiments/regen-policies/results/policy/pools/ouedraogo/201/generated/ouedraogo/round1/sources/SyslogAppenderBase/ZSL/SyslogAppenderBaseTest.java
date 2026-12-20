package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SyslogAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link Layout} used for the tests.
     */
    private static class TestLayout implements Layout<String> {
        private String lastEvent;

        @Override
        public String doLayout(String event) {
            lastEvent = event;
            return event;
        }

        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // LifeCycle methods – no‑op for the test
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ContextAware methods – delegated to a dummy ContextAwareBase
        private final ContextAwareBase ca = new ContextAwareBase();
        @Override public void setContext(ch.qos.logback.core.Context context) { ca.setContext(context); }
        @Override public ch.qos.logback.core.Context getContext() { return ca.getContext(); }
        @Override public void addStatus(Status status) { ca.addStatus(status); }
        @Override public void addInfo(String msg) { ca.addInfo(msg); }
        @Override public void addInfo(String msg, Throwable ex) { ca.addInfo(msg, ex); }
        @Override public void addWarn(String msg) { ca.addWarn(msg); }
        @Override public void addWarn(String msg, Throwable ex) { ca.addWarn(msg, ex); }
        @Override public void addError(String msg) { ca.addError(msg); }
        @Override public void addError(String msg, Throwable ex) { ca.addError(msg, ex); }
    }

    /**
     * Concrete subclass of {@link SyslogAppenderBase} that supplies
     * the abstract methods with simple test doubles.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {
        private final SyslogOutputStream mockedStream;
        private final Layout<String> testLayout;

        TestSyslogAppender(SyslogOutputStream mockedStream, Layout<String> testLayout) {
            this.mockedStream = mockedStream;
            this.testLayout = testLayout;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            return mockedStream;
        }

        @Override
        public Layout<String> buildLayout() {
            return testLayout;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0; // not used in the current tests
        }

        // expose protected members for assertions
        public Layout<String> getInternalLayout() {
            return layout;
        }

        public SyslogOutputStream getInternalSos() {
            return sos;
        }
    }

    private SyslogOutputStream mockStream;
    private TestLayout layout;
    private TestSyslogAppender appender;

    @Before
    public void setUp() throws Exception {
        mockStream = mock(SyslogOutputStream.class);
        // make getSendBufferSize() behave like a real method – the class actually defines it
        when(mockStream.getSendBufferSize()).thenReturn(4096);
        layout = new TestLayout();
        appender = new TestSyslogAppender(mockStream, layout);
    }

    // -------------------------------------------------------------------------
    // facilityStringToint tests
    // -------------------------------------------------------------------------

    @Test
    public void facilityStringToInt_ValidValues() {
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_MAIL, SyslogAppenderBase.facilityStringToint("MaIl"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LOCAL7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void facilityStringToInt_InvalidValueThrows() {
        SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
    }

    // -------------------------------------------------------------------------
    // start() tests
    // -------------------------------------------------------------------------

    @Test
    public void start_WithoutFacility_ShouldNotStart() {
        // facilityStr is null by default
        appender.start();
        assertFalse("Appender must not start when facility is missing", appender.isStarted());
        // layout should stay null because start aborts before buildLayout()
        assertNull(appender.getInternalLayout());
    }

    @Test
    public void start_WithFacility_DefaultMaxMessageSizeIsCalculated() {
        appender.setFacility("USER");
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // maxMessageSize defaults to min(sendBufferSize, MAX_MESSAGE_SIZE_LIMIT)
        assertEquals(4096, appender.getMaxMessageSize());
        // charset should be set to default charset when not supplied
        assertNotNull(appender.getCharset());
        // layout must have been built by the appender
        assertSame(layout, appender.getInternalLayout());
        // the mocked stream must have been stored
        assertSame(mockStream, appender.getInternalSos());
    }

    @Test
    public void start_WithFacility_AndExplicitMaxMessageSize_LargerThanDatagram_ShouldWarnButStart() throws Exception {
        // make the mocked stream report a small datagram size
        when(mockStream.getSendBufferSize()).thenReturn(2000);

        appender.setFacility("LOCAL0");
        appender.setMaxMessageSize(5000); // larger than 2000
        appender.start();

        assertTrue(appender.isStarted());
        // maxMessageSize must stay as the user‑supplied value
        assertEquals(5000, appender.getMaxMessageSize());

        // Verify that a warning was issued – we inspect the StatusManager attached to the appender
        StatusManager sm = appender.getStatusManager();
        List<Status> warnings = sm.getCopyOfStatusList();
        boolean found = warnings.stream().anyMatch(s -> s.getLevel() == Status.WARN);
        assertTrue("A warning about oversized maxMessageSize should have been logged", found);
    }

    // -------------------------------------------------------------------------
    // append() tests
    // -------------------------------------------------------------------------

    @Test
    public void append_WhenNotStarted_ShouldDoNothing() throws IOException {
        // do NOT call start()
        appender.append("Message");
        verifyZeroInteractions(mockStream);
    }

    @Test
    public void append_LayoutReturnsNull_ShouldNotWrite() {
        appender.setFacility("USER");
        // layout that returns null
        Layout<String> nullLayout = mock(Layout.class);
        when(nullLayout.doLayout(anyString())).thenReturn(null);
        // replace the internal layout with the null‑returning one
        appender = new TestSyslogAppender(mockStream, nullLayout);
        appender.setFacility("USER");
        appender.start();

        appender.append("anything");
        verifyZeroInteractions(mockStream);
    }

    @Test
    public void append_MessageLongerThanMaxMessageSize_IsTruncated() throws IOException {
        appender.setFacility("USER");
        appender.setMaxMessageSize(5); // very small on purpose
        appender.start();

        String longMessage = "ABCDEFGHIJ"; // 10 chars
        appender.append(longMessage);

        // capture the byte array that was written
        ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
        verify(mockStream).write(captor.capture(), eq(0), anyInt());

        byte[] written = captor.getValue();
        String writtenStr = new String(written, 0, 5, appender.getCharset());
        assertEquals("ABCDE", writtenStr);
    }

    @Test
    public void append_ValidMessage_WritesAndFlushes() throws IOException {
        appender.setFacility("USER");
        appender.start();

        String msg = "hello";
        appender.append(msg);

        // verify order: write -> flush
        InOrder inOrder = inOrder(mockStream);
        inOrder.verify(mockStream).write(msg.getBytes(appender.getCharset()));
        inOrder.verify(mockStream).flush();
    }

    // -------------------------------------------------------------------------
    // setLayout() warning test
    // -------------------------------------------------------------------------

    @Test
    public void setLayout_ShouldEmitWarningAndLeaveLayoutUnchanged() {
        Layout<String> dummyLayout = mock(Layout.class);
        // calling setLayout should not replace the internal layout
        appender.setLayout(dummyLayout);

        // The internal layout is still null (it will be built during start())
        assertNull(appender.getInternalLayout());

        // The warning is recorded in the StatusManager
        StatusManager sm = appender.getStatusManager();
        List<Status> warns = sm.getCopyOfStatusList();
        boolean warningFound = warns.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("The layout of a SyslogAppender cannot be set directly"));
        assertTrue("A warning about setting the layout directly should be logged", warningFound);
    }

    // -------------------------------------------------------------------------
    // Getter / Setter simple tests
    // -------------------------------------------------------------------------

    @Test
    public void gettersAndSetters_WorkAsExpected() {
        appender.setSyslogHost("myhost");
        assertEquals("myhost", appender.getSyslogHost());

        appender.setFacility("LOCAL3");
        assertEquals("LOCAL3", appender.getFacility());

        appender.setPort(1234);
        assertEquals(1234, appender.getPort());

        appender.setMaxMessageSize(7777);
        assertEquals(7777, appender.getMaxMessageSize());

        appender.setSuffixPattern("%msg%n");
        assertEquals("%msg%n", appender.getSuffixPattern());

        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertEquals(utf8, appender.getCharset());
    }

    // -------------------------------------------------------------------------
    // stop() test – ensure underlying stream is closed
    // -------------------------------------------------------------------------

    @Test
    public void stop_ClosesUnderlyingStream() {
        appender.setFacility("USER");
        appender.start();

        appender.stop();

        verify(mockStream).close();
        assertFalse(appender.isStarted());
    }
}
