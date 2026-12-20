package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.UnknownHostException;
import java.net.SocketException;

import static org.junit.Assert.*;

public class SyslogAppenderBase_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // Create a spy of a concrete SyslogAppenderBase implementation
        TestSyslogAppender appender = Mockito.spy(new TestSyslogAppender());

        // Mandatory facility string – otherwise start() would record an error and not start
        appender.setFacilityStr("LOCAL0");

        // Force default maxMessageSize handling
        appender.setMaxMessageSize(0);

        // Ensure layout is null so that buildLayout() is exercised
        appender.setLayout(null);

        // Mock the SyslogOutputStream that createOutputStream() should return
        SyslogOutputStream mockSos = Mockito.mock(SyslogOutputStream.class);
        Mockito.when(mockSos.getSendBufferSize()).thenReturn(1024);

        // Stub createOutputStream() to return our mock
        Mockito.doReturn(mockSos).when(appender).createOutputStream();

        // Invoke the method under test
        appender.start();

        // Verify that buildLayout() was called because layout was null
        Mockito.verify(appender).buildLayout();

        // Verify that the appender is marked as started (i.e., super.start() was called)
        assertTrue("Appender should be started", appender.isStarted());

        // Verify that maxMessageSize was set to the default (min(systemDatagramSize, limit))
        int expectedMax = Math.min(1024, SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT);
        Field maxMsgField = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        maxMsgField.setAccessible(true);
        int actualMax = (int) maxMsgField.get(appender);
        assertEquals("maxMessageSize should be defaulted correctly", expectedMax, actualMax);
    }

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} required for testing.
     * The generic type parameter is {@code Object} because the concrete type is irrelevant for the start() logic.
     */
    static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        /* --------------------------------------------------------------------- */
        /*  Implement the abstract methods required by SyslogAppenderBase        */
        /* --------------------------------------------------------------------- */

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 514;
        }

        @Override
        protected String getFacility() {
            return "LOCAL0";
        }

        @Override
        protected String getSuffixPattern() {
            return "";
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // For the purpose of this test the exact severity is irrelevant.
            // Returning a constant that is a valid syslog severity (e.g., INFO = 6).
            return 6;
        }

        /* --------------------------------------------------------------------- */
        /*  Helper methods to expose protected setters of the superclass          */
        /* --------------------------------------------------------------------- */

        /** Expose the protected {@code facilityStr} field. */
        public void setFacilityStr(String facilityStr) {
            this.facilityStr = facilityStr;
        }

        /** Expose the protected {@code maxMessageSize} field. */
        public void setMaxMessageSize(int maxMessageSize) {
            this.maxMessageSize = maxMessageSize;
        }

        /** Expose the protected {@code layout} field. */
        @Override
        public void setLayout(Layout<Object> layout) {
            this.layout = layout;
        }
    }
}
