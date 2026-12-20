package ch.qos.logback.core.net;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.net.SyslogAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.assertTrue;

public class SyslogAppenderBase_setLayout_14_SBTest {

    @Test
    public void testSetLayout() {
        // Create a concrete SyslogAppender (subclass of SyslogAppenderBase) and give it a context
        SyslogAppender appender = new SyslogAppender();
        LoggerContext context = new LoggerContext();
        appender.setContext(context);

        // Mock a Layout – the actual type does not matter because the method should reject it
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> mockLayout = Mockito.mock(Layout.class);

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
