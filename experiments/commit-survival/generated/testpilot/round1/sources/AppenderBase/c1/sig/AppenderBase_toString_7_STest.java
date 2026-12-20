package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_toString_7_STest {

    // Minimal concrete implementation of the abstract AppenderBase
    private static class DummyAppender<E> extends AppenderBase<E> {
        @Override
        protected void append(E eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testToString() {
        // Create an appender without a name – the default should be "null"
        DummyAppender<String> appender = new DummyAppender<>();
        String expectedWithoutName = DummyAppender.class.getName() + "[null]";
        assertEquals("toString() should include class name and null name when not set",
                     expectedWithoutName, appender.toString());

        // Set a name and verify the string reflects it
        String name = "myAppender";
        appender.setName(name);
        String expectedWithName = DummyAppender.class.getName() + "[" + name + "]";
        assertEquals("toString() should include class name and the assigned name",
                     expectedWithName, appender.toString());
    }
}
