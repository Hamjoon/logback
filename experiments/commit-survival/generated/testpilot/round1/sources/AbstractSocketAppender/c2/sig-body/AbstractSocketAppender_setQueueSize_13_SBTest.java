package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SBTest {

    @Test
    public void testSetQueueSize() throws Exception {
        // Create a real‑method mock of the abstract class so that the actual
        // implementation of setQueueSize(int) is executed.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Set a specific queue size.
        int expectedQueueSize = 512;
        appender.setQueueSize(expectedQueueSize);

        // Use reflection to read the protected field 'queueSize' and verify it.
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        int actualQueueSize = (int) queueSizeField.get(appender);

        assertEquals("Queue size should be set to the value passed to setQueueSize()", expectedQueueSize, actualQueueSize);
    }
}
