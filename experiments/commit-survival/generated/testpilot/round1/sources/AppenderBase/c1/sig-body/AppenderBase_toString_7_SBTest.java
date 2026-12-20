package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_toString_7_SBTest {

    /**
     * A minimal concrete implementation of {@link AppenderBase} so that we can
     * instantiate it and exercise the {@code toString()} implementation.
     */
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testToString() {
        // Arrange: create a concrete appender and give it a name.
        TestAppender appender = new TestAppender();
        String expectedName = "myAppender";
        appender.setName(expectedName);

        // Act: obtain the string representation.
        String actual = appender.toString();

        // Assert: the format must be "fullClassName[name]".
        String expected = TestAppender.class.getName() + "[" + expectedName + "]";
        assertEquals("AppenderBase.toString() did not produce the expected format", expected, actual);
    }
}
