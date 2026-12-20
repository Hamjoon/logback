package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#isAttached(Appender)}.
 */
public class AsyncAppenderBase_isAttached_20_SBTest {

    @Test
    public void testIsAttached() {
        // Create a concrete AsyncAppenderBase instance (the abstract append method is a no‑op).
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no operation needed for this test
            }
        };

        // Mock two distinct appenders.
        Appender<Object> attachedAppender = Mockito.mock(Appender.class);
        Appender<Object> notAttachedAppender = Mockito.mock(Appender.class);

        // Attach only the first appender.
        asyncAppender.addAppender(attachedAppender);

        // Verify that isAttached reports true for the attached appender.
        assertTrue("Appender should be reported as attached", asyncAppender.isAttached(attachedAppender));

        // Verify that isAttached reports false for an appender that was never added.
        assertFalse("Appender should be reported as not attached", asyncAppender.isAttached(notAttachedAppender));
    }
}
