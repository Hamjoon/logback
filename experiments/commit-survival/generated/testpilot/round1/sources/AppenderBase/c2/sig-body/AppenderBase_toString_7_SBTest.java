package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_toString_7_SBTest {

    // Simple concrete subclass of AppenderBase for testing purposes
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op: we only need a concrete implementation to instantiate the class
        }
    }

    @Test
    public void testToString() {
        TestAppender appender = new TestAppender();

        // Verify the default representation when name is not set (null)
        String defaultRepresentation = appender.toString();
        String expectedDefault = TestAppender.class.getName() + "[null]";
        assertEquals("toString() should include class name and null when name is not set",
                     expectedDefault, defaultRepresentation);

        // Set a name and verify the representation reflects the new name
        appender.setName("myAppender");
        String namedRepresentation = appender.toString();
        String expectedNamed = TestAppender.class.getName() + "[myAppender]";
        assertEquals("toString() should include class name and the assigned name",
                     expectedNamed, namedRepresentation);
    }
}
