package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_toString_7_STest {

    @Test
    public void testToString() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No operation needed for this test
            }
        };

        // Set a known name
        appender.setName("testAppender");

        // Invoke toString()
        String actual = appender.toString();

        // Expected format: fully‑qualified class name followed by '[' + name + ']'
        String expected = appender.getClass().getName() + "[testAppender]";

        // Verify the implementation matches the expected format
        assertEquals(expected, actual);
    }
}
