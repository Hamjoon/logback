package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_toString_7_STest {

    // Minimal concrete implementation of the abstract AppenderBase
    private static class DummyAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No operation needed for this test
        }
    }

    @Test
    public void testToString() {
        DummyAppender appender = new DummyAppender();
        String name = "myAppender";
        appender.setName(name);

        // Expected format: fully‑qualified class name followed by '[' + name + ']'
        String expected = DummyAppender.class.getName() + "[" + name + "]";

        assertEquals("AppenderBase.toString() should return class name and appender name",
                     expected, appender.toString());
    }
}
