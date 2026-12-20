package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class AppenderBase_toString_7_SBTest {

    @Test
    public void testToString() {
        // Create a minimal concrete AppenderBase instance via an anonymous subclass
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // 1. Verify the representation when the name is not set (should be "null")
        String defaultToString = appender.toString();
        assertThat(defaultToString, Matchers.endsWith("[null]"));

        // 2. Set a name and verify the full representation
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        String actualToString = appender.toString();
        String expectedToString = appender.getClass().getName() + "[" + expectedName + "]";
        assertEquals(expectedToString, actualToString);
    }
}
