package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SBTest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Define a test value and invoke the setter.
        int expectedSize = 42;
        appender.setClientQueueSize(expectedSize);

        // Use reflection to read the private field that stores the value.
        Field clientQueueSizeField = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        clientQueueSizeField.setAccessible(true);
        int actualSize = (int) clientQueueSizeField.get(appender);

        // Verify that the setter correctly updated the field.
        assertEquals("clientQueueSize should be set to the value passed to setClientQueueSize",
                expectedSize, actualSize);
    }
}
