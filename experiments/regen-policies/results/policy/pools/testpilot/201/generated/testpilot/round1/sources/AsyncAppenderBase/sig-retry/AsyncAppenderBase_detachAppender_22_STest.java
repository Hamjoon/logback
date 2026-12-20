package ch.qos.logback.core;

import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(Appender)}.
 */
public class AsyncAppenderBase_detachAppender_22_STest {

    /** Simple event class used for the generic type of the appender. */
    private static final class TestEvent {
        // no fields needed for this test
    }

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that can be
     * instantiated without pulling in the {@code logback-classic} module.
     */
    private static final class SimpleAsyncAppender extends AsyncAppenderBase<TestEvent> {
        @Override
        protected void append(TestEvent eventObject) {
            // No-op – we never actually append anything in this test.
        }
    }

    @Test
    public void testDetachAppender() {
        // Create a concrete AsyncAppender (a concrete subclass of AsyncAppenderBase)
        SimpleAsyncAppender asyncAppender = new SimpleAsyncAppender();
        asyncAppender.setContext(new ContextBase());
        asyncAppender.start();

        // Mock two appenders of the appropriate generic type
        @SuppressWarnings("unchecked")
        Appender<TestEvent> attachedAppender = (Appender<TestEvent>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> nonAttachedAppender = (Appender<TestEvent>) Mockito.mock(Appender.class);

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
