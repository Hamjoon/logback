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

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // 1. When the name is not set, toString should contain the class name and the literal "null"
        String defaultString = appender.toString();
        assertThat(defaultString, Matchers.startsWith(appender.getClass().getName()));
        assertThat(defaultString, Matchers.containsString("null"));

        // 2. After setting a name, toString should embed that name inside brackets
        appender.setName("myTestAppender");
        String namedString = appender.toString();
        String expected = appender.getClass().getName() + "[myTestAppender]";
        assertEquals(expected, namedString);
    }
}
