package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_STest {

    // Minimal concrete implementation of the abstract class
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Arrange
        TestSocketAppender appender = new TestSocketAppender();
        int timeoutMs = 12345;

        // Act
        appender.setAcceptConnectionTimeout(timeoutMs);

        // Assert – use reflection to read the private field that stores the timeout
        Field field = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        field.setAccessible(true);
        Object fieldValue = field.get(appender);

        // The field is expected to be a Duration instance
        assertNotNull("acceptConnectionTimeout field should not be null", fieldValue);
        assertTrue("acceptConnectionTimeout should be a Duration", fieldValue instanceof Duration);
        Duration duration = (Duration) fieldValue;
        assertEquals("Duration should reflect the value passed to the setter",
                timeoutMs, duration.getMilliseconds());
    }
}
