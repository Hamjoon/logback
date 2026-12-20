package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.ServerSocketAppender;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 * The test creates a concrete {@link ServerSocketAppender} instance, invokes the
 * setter and verifies (via reflection) that the internal {@code clientQueueSize}
 * field is updated accordingly.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SDTest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Use the concrete implementation provided by Logback
        ServerSocketAppender<Object> appender = new ServerSocketAppender<>();

        // Access the (protected) clientQueueSize field via reflection
        Field queueSizeField = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);

        // Verify the default value (logback's default is 256)
        int defaultSize = (int) queueSizeField.get(appender);
        assertEquals("Default clientQueueSize should be 256", 256, defaultSize);

        // Change the queue size using the public setter
        int newSize = 123;
        appender.setClientQueueSize(newSize);

        // Verify that the field now holds the new value
        int actualSize = (int) queueSizeField.get(appender);
        assertEquals("clientQueueSize should be updated by setClientQueueSize", newSize, actualSize);
    }
}
