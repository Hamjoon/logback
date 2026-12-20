package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Test that {@link SyslogAppenderBase#setLayout(Layout)} rejects direct layout
 * assignment and records a WARN status.
 */
public class SyslogAppenderBase_setLayout_14_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for the test.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected String getFacility() {
            return "LOCAL0";
        }

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 514;
        }

        @Override
        protected String getSuffixPattern() {
            return "";
        }

        @Override
        protected String getStackTracePattern() {
            return "";
        }

        @Override
        protected String getMessageConverter() {
            return "";
        }
    }

    @Test
    public void testSetLayout() {
        // Create a concrete SyslogAppenderBase and give it a context
        DummySyslogAppender appender = new DummySyslogAppender();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Mock a Layout – the actual type does not matter because the method should reject it
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Invoke the method under test
        appender.setLayout(mockLayout);

        // Retrieve the statuses that were recorded by the appender's context
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();

        // Verify that a WARN status with the expected message was added
        boolean warningFound = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("The layout of a SyslogAppender cannot be set directly"));

        assertTrue("Expected warning about setting layout directly was not emitted", warningFound);
    }
}
