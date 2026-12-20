package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_toString_7_SBTest {

    /**
     * Simple concrete implementation of {@link UnsynchronizedAppenderBase}
     * used only for exercising the {@code toString()} method.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need actual logging behaviour.
        }
    }

    @Test
    public void testToString() {
        // Create an instance of the concrete subclass.
        TestAppender appender = new TestAppender();

        // 1. Verify the default representation when the name has not been set.
        String defaultString = appender.toString();
        assertEquals(TestAppender.class.getName() + "[null]", defaultString);

        // 2. Set a name and verify that the representation reflects it.
        appender.setName("myAppender");
        String namedString = appender.toString();
        assertEquals(TestAppender.class.getName() + "[myAppender]", namedString);
    }
}
