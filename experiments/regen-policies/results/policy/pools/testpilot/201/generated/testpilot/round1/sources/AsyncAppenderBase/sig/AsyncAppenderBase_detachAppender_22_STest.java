package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.classic.AsyncAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(Appender)}.
 */
public class AsyncAppenderBase_detachAppender_22_STest {

    @Test
    public void testDetachAppender() {
        // Create a concrete AsyncAppender (a concrete subclass of AsyncAppenderBase)
        AsyncAppender asyncAppender = new AsyncAppender();
        asyncAppender.setContext(new ContextBase());
        asyncAppender.start();

        // Mock two appenders of the appropriate generic type
        @SuppressWarnings("unchecked")
        Appender<ILoggingEvent> attachedAppender = (Appender<ILoggingEvent>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<ILoggingEvent> nonAttachedAppender = (Appender<ILoggingEvent>) Mockito.mock(Appender.class);

        // Attach the first appender and verify the attachment
        asyncAppender.addAppender(attachedAppender);
        assertTrue("Appender should be attached after addAppender()", asyncAppender.isAttached(attachedAppender));

        // Detach the attached appender and verify the result
        boolean detached = asyncAppender.detachAppender(attachedAppender);
        assertTrue("detachAppender should return true for an attached appender", detached);
        assertFalse("Appender should no longer be attached after detach", asyncAppender.isAttached(attachedAppender));

        // Attempt to detach an appender that was never attached
        boolean notDetached = asyncAppender.detachAppender(nonAttachedAppender);
        assertFalse("detachAppender should return false when the appender was not attached", notDetached);
    }
}
