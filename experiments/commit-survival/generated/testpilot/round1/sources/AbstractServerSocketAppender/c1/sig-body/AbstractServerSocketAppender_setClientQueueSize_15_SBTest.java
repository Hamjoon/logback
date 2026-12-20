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
public class AbstractServerSocketAppender_setClientQueueSize_15_SBTest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Create a real‑method mock of the abstract class so that the concrete
        // implementation of setClientQueueSize(int) is executed.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Verify the default value (the field is initialised to 0 in the source).
        Field field = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        field.setAccessible(true);
        assertEquals("Default clientQueueSize should be 0", 0, field.getInt(appender));

        // Set a new queue size and verify that the field is updated.
        int newSize = 128;
        appender.setClientQueueSize(newSize);
        assertEquals("clientQueueSize should be updated by setClientQueueSize",
                newSize, field.getInt(appender));
    }
}
