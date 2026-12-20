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

    /**
     * Use the concrete {@link SocketAppender} (a concrete subclass of
     * {@link AbstractSocketAppender}) instead of creating our own minimal
     * implementation.  This avoids having to implement the abstract
     * {@code getPST()} method that {@code AbstractSocketAppender} declares.
     */
    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Arrange
        SocketAppender appender = new SocketAppender(); // concrete subclass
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
