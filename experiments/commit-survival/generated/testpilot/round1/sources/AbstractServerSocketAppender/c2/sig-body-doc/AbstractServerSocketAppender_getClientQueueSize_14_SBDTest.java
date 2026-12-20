package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SBDTest {

    @Test
    public void testGetClientQueueSize() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        AbstractServerSocketAppender<Object> appender =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // The field `clientQueueSize` is protected in the real class.
        // Use reflection to set it to a known value.
        int expectedSize = 57;
        Field queueSizeField = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        queueSizeField.setInt(appender, expectedSize);

        // Verify that the getter returns the value we set.
        int actualSize = appender.getClientQueueSize();
        assertEquals("The client queue size returned by getClientQueueSize() should match the value set via reflection.",
                     expectedSize, actualSize);
    }
}
