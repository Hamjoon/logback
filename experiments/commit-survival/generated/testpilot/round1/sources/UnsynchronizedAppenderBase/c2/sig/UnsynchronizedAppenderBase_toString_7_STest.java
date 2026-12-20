package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link UnsynchronizedAppenderBase#toString()}.
 */
public class UnsynchronizedAppenderBase_toString_7_STest {

    /**
     * A minimal concrete implementation of {@link UnsynchronizedAppenderBase}
     * required for instantiation.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testToString() {
        // Create an instance of the concrete test appender
        TestAppender appender = new TestAppender();

        // 1. Verify the default string representation (name is null)
        String defaultStr = appender.toString();
        // It must start with the fully‑qualified class name
        assertThat(defaultStr, Matchers.startsWith(TestAppender.class.getName()));
        // And contain the literal "null" for the unset name
        assertThat(defaultStr, Matchers.containsString("null"));

        // 2. Set a name and verify the string representation reflects it
        appender.setName("myAppender");
        String namedStr = appender.toString();
        String expected = TestAppender.class.getName() + "[myAppender]";
        assertEquals(expected, namedStr);
    }
}
