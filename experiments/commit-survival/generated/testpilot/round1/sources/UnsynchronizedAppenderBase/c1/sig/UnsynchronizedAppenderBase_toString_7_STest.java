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
        // Create a concrete instance of the abstract class
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // 1. Verify representation when a name is set
        appender.setName("testAppender");
        String withName = appender.toString();

        // The string should start with the class name (including the anonymous subclass suffix)
        assertThat(withName, Matchers.startsWith(UnsynchronizedAppenderBase.class.getName()));
        // and end with the name inside brackets
        assertThat(withName, Matchers.endsWith("[testAppender]"));

        // 2. Verify representation when the name is null
        appender.setName(null);
        String withNullName = appender.toString();

        // The suffix should contain the literal "null"
        assertThat(withNullName, Matchers.endsWith("[null]"));
    }
}
