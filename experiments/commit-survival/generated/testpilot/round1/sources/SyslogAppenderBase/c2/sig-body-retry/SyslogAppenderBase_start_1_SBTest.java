package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.List;

import static org.junit.Assert.*;

public class SyslogAppenderBase_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the SyslogWriter that SyslogAppenderBase expects
        SyslogAppenderBase.SyslogWriter mockWriter = Mockito.mock(SyslogAppenderBase.SyslogWriter.class);
        // pretend the underlying socket can send 2048‑byte datagrams
        Mockito.when(mockWriter.getSendBufferSize()).thenReturn(2048);

        // mock a Layout – its behaviour is not relevant for this test
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // concrete appender that exposes the protected members we need to inspect
        TestAppender appender = new TestAppender();
        appender.setMockWriter(mockWriter);
        appender.setMockLayout(mockLayout);

        // required configuration: facility must be set, charset left null,
        // maxMessageSize left at its default (0) so the code will compute it.
        appender.setFacilityStr("LOCAL0");
        appender.setCharset(null);
        appender.setMaxMessageSize(0);

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert ---------------------------------------------------------
        // the appender should have started because there were no configuration errors
        assertTrue("Appender should be started", appender.isStarted());

        // charset should have been defaulted to the platform default
        assertNotNull("Charset should be defaulted", appender.getCharsetField());

        // maxMessageSize should be the smaller of the system datagram size and the
        // hard‑coded limit defined in SyslogAppenderBase
        int expected = Math.min(2048, SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT);
        assertEquals("maxMessageSize should be defaulted correctly", expected, appender.getMaxMessageSizeField());

        // an INFO status about defaulting maxMessageSize must have been recorded
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        boolean foundInfo = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.INFO && s.getMessage().contains("Defaulting maxMessageSize"));
        assertTrue("Info status about defaulting maxMessageSize should be present", foundInfo);
    }

    // -----------------------------------------------------------------------
    // Helper concrete implementation of SyslogAppenderBase that allows us to
    // inject mocks and read protected fields.
    // -----------------------------------------------------------------------
    private static class TestAppender extends SyslogAppenderBase<Object> {

        private SyslogAppenderBase.SyslogWriter mockWriter;
        private Layout<Object> mockLayout;

        // expose setters for the protected fields used by start()
        public void setFacilityStr(String facility) {
            this.facilityStr = facility;
        }

        public void setMockWriter(SyslogAppenderBase.SyslogWriter writer) {
            this.mockWriter = writer;
        }

        public void setMockLayout(Layout<Object> layout) {
            this.mockLayout = layout;
        }

        // expose the fields we want to assert on
        public Charset getCharsetField() {
            return this.charset;
        }

        public int getMaxMessageSizeField() {
            return this.maxMessageSize;
        }

        // -------------------------------------------------------------------
        // Implement abstract methods required by SyslogAppenderBase
        // -------------------------------------------------------------------
        @Override
        public SyslogAppenderBase.SyslogWriter createOutputStream() throws UnknownHostException, SocketException {
            // In the test we simply return the pre‑configured mock
            return mockWriter;
        }

        @Override
        public Layout<Object> buildLayout() {
            // Return the mock layout – its content is irrelevant for this test
            return mockLayout;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO = 6) – the exact value is irrelevant for this test
            return 6;
        }

        // The abstract method from AppenderBase that must be implemented,
        // but its body is not exercised by start().
        @Override
        protected void append(Object eventObject) {
            // no‑op for this test
        }
    }
}
