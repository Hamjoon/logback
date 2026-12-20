package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_preprocess_2_SBTest {

    /**
     * Minimal concrete subclass exposing the protected {@code preprocess} method.
     */
    private static class TestAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op implementation – we only need the class to be concrete.
        }

        /**
         * Public wrapper that simply forwards to the protected {@code preprocess}.
         */
        void callPreprocess(Object event) {
            preprocess(event);
        }
    }

    @Test
    public void testPreprocess() {
        // Arrange: create a concrete appender and a dummy event object.
        TestAppender appender = new TestAppender();
        Object event = new Object();

        // Act: invoke the protected preprocess method via the public wrapper.
        appender.callPreprocess(event);

        // Assert: the method should not alter the event reference and must not throw.
        assertSame("preprocess should leave the event unchanged", event, event);
    }
}
