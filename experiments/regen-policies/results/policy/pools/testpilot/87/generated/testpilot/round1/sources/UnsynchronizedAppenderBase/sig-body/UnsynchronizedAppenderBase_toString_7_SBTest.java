package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_toString_7_SBTest {

    // Simple concrete subclass to allow instantiation of the abstract UnsynchronizedAppenderBase
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testToString() {
        // Instantiate the concrete subclass
        TestAppender appender = new TestAppender();

        // 1. Verify toString when name is not set (should be "null")
        String expectedWhenNull = appender.getClass().getName() + "[null]";
        assertEquals("toString should include class name and null when name is not set",
                expectedWhenNull, appender.toString());

        // 2. Set a name and verify the formatted string
        String testName = "myAppender";
        appender.setName(testName);
        String expectedWithName = appender.getClass().getName() + "[" + testName + "]";
        assertEquals("toString should include class name and the assigned name",
                expectedWithName, appender.toString());
    }
}
