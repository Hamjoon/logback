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
public class AbstractServerSocketAppender_setClientQueueSize_15_SBDTest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the
        // concrete setter without having to implement all abstract members.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Choose an arbitrary queue size and set it.
        int expectedSize = 123;
        appender.setClientQueueSize(expectedSize);

        // Verify that the private field was updated.
        Field clientQueueSizeField = AbstractServerSocketAppender.class
                .getDeclaredField("clientQueueSize");
        clientQueueSizeField.setAccessible(true);
        int actualSize = (int) clientQueueSizeField.get(appender);

        assertEquals("clientQueueSize should be updated by setClientQueueSize",
                expectedSize, actualSize);
    }
}
