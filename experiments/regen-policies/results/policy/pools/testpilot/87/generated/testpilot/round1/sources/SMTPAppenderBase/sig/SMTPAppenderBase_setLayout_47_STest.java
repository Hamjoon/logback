package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setLayout(Layout)}.
 */
public class SMTPAppenderBase_setLayout_47_STest {

    @Test
    public void testSetLayout() {
        // Arrange: create a concrete SMTPAppender (which extends SMTPAppenderBase)
        SMTPAppender appender = new SMTPAppender();

        // Create a mock Layout for ILoggingEvent
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> mockLayout = (Layout<ILoggingEvent>) Mockito.mock(Layout.class);

        // Act: set the layout on the appender
        appender.setLayout(mockLayout);

        // Assert: the layout stored inside the appender is the same instance we passed
        assertSame("The layout should be stored unchanged", mockLayout, appender.getLayout());
    }
}
