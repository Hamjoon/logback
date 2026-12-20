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

/**
 * Tests for {@link AsyncAppenderBase#isAttached(ch.qos.logback.core.Appender)}.
 */
public class AsyncAppenderBase_isAttached_19_SBTest {

    @Test
    public void testIsAttached() {
        // Create a concrete AsyncAppenderBase instance (append is a no‑op for the test)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };

        // Mock two appenders: one that will be attached, one that will not
        @SuppressWarnings("unchecked")
        Appender<String> attachedAppender = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> notAttachedAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the first appender
        asyncAppender.addAppender(attachedAppender);

        // Verify that isAttached returns true for the attached appender
        assertTrue("Appender should be reported as attached", asyncAppender.isAttached(attachedAppender));

        // Verify that isAttached returns false for an appender that was never added
        assertFalse("Appender should be reported as not attached", asyncAppender.isAttached(notAttachedAppender));
    }
}
