package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_toString_7_STest {

    // Minimal concrete implementation of the abstract AppenderBase
    private static class DummyAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testToString() {
        DummyAppender appender = new DummyAppender();

        // When name is not set, toString should contain "null"
        String expectedWithoutName = DummyAppender.class.getName() + "[null]";
        assertEquals(expectedWithoutName, appender.toString());

        // Set a name and verify the string reflects it
        String name = "myAppender";
        appender.setName(name);
        String expectedWithName = DummyAppender.class.getName() + "[" + name + "]";
        assertEquals(expectedWithName, appender.toString());

        // Changing the name again should be reflected
        String newName = "anotherName";
        appender.setName(newName);
        String expectedWithNewName = DummyAppender.class.getName() + "[" + newName + "]";
        assertEquals(expectedWithNewName, appender.toString());
    }
}
