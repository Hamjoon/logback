package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_STest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the
        // concrete setter while leaving abstract methods untouched.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the queue size.
        Field queueSizeField = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);

        // Verify the default value (logback uses 256 as the default, but we only assert it is >0).
        int defaultSize = (int) queueSizeField.get(appender);
        assertThat("Default clientQueueSize should be positive", defaultSize, Matchers.greaterThan(0));

        // Set a new queue size and verify that the field is updated accordingly.
        int newSize = 123;
        appender.setClientQueueSize(newSize);
        int actualSize = (int) queueSizeField.get(appender);
        assertEquals("clientQueueSize should be updated by setClientQueueSize", newSize, actualSize);
    }
}
