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

        // 1. Verify the default representation when no name has been set
        String defaultStr = appender.toString();
        String className = appender.getClass().getName();
        assertThat("toString should start with the concrete class name", defaultStr,
                Matchers.startsWith(className));
        assertThat("toString should contain empty brackets when name is null", defaultStr,
                Matchers.containsString("[]"));

        // 2. Set a name and verify the representation includes it
        appender.setName("myAppender");
        String namedStr = appender.toString();
        assertEquals("Representation with name should be ClassName[name]",
                className + "[myAppender]", namedStr);
    }
}
