package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link AsyncAppenderBase#isAttached(Appender)} method.
 */
public class AsyncAppenderBase_isAttached_19_SBTest {

    @Test
    public void testIsAttached() {
        // Create a concrete instance of the abstract AsyncAppenderBase.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        // Mock an appender and attach it.
        @SuppressWarnings("unchecked")
        Appender<Object> attachedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        asyncAppender.addAppender(attachedAppender);

        // Verify that the attached appender is reported as attached.
        assertTrue("Appender should be reported as attached", asyncAppender.isAttached(attachedAppender));

        // Mock a different appender that is NOT attached.
        @SuppressWarnings("unchecked")
        Appender<Object> notAttachedAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Verify that the non‑attached appender is reported as not attached.
        assertFalse("Appender should be reported as not attached", asyncAppender.isAttached(notAttachedAppender));
    }

    /**
     * Minimal concrete subclass of {@link AsyncAppenderBase} required for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in attachment behaviour.
        }
    }
}
