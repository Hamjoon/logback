package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code isAttached(Appender<E>)} method of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_isAttached_20_SBTest {

    @Test
    public void testIsAttached() {
        // Create a concrete AsyncAppenderBase instance for String events
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<>();

        // Mock an Appender that will be attached
        @SuppressWarnings("unchecked")
        Appender<String> attachedAppender = Mockito.mock(Appender.class);
        // Mock another Appender that will NOT be attached
        @SuppressWarnings("unchecked")
        Appender<String> notAttachedAppender = Mockito.mock(Appender.class);

        // Initially, neither appender is attached
        assertFalse("Appender should not be attached before adding", asyncAppender.isAttached(attachedAppender));
        assertFalse("Other appender should not be attached", asyncAppender.isAttached(notAttachedAppender));

        // Attach the first appender
        asyncAppender.addAppender(attachedAppender);

        // Verify that isAttached reflects the current state
        assertTrue("Appender should be reported as attached after adding", asyncAppender.isAttached(attachedAppender));
        assertFalse("Unadded appender should still be reported as not attached", asyncAppender.isAttached(notAttachedAppender));
    }
}
