package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SDTest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods are executed.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Verify the default (implementation‑specific) value is not the test value.
        // (We do not rely on a particular default; we just ensure the field changes.)
        int testSize = 777;
        appender.setClientQueueSize(testSize);

        // Use reflection to read the private field that stores the queue size.
        Field clientQueueSizeField = AbstractServerSocketAppender.class
                .getDeclaredField("clientQueueSize");
        clientQueueSizeField.setAccessible(true);
        int actualSize = (int) clientQueueSizeField.get(appender);

        // Assert that the setter correctly updated the internal state.
        assertEquals("clientQueueSize should be set to the value passed to setClientQueueSize",
                testSize, actualSize);
    }
}
