package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_toString_7_SBTest {

    @Test
    public void testToString() {
        // Create a concrete AppenderBase instance via an anonymous subclass
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // 1. Verify the representation when the name has not been set (should be null)
        String defaultToString = appender.toString();
        assertEquals(appender.getClass().getName() + "[null]", defaultToString);

        // 2. Set a name and verify the representation reflects the new name
        appender.setName("myAppender");
        String namedToString = appender.toString();
        assertEquals(appender.getClass().getName() + "[myAppender]", namedToString);
    }
}
