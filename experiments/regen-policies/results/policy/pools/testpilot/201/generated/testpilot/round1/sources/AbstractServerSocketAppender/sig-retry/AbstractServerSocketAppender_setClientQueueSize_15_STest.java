package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_STest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Use a concrete subclass supplied by Logback.  ServerSocketAppender is a
        // non‑abstract implementation of AbstractServerSocketAppender, so we can
        // instantiate it directly without having to provide dummy implementations
        // for the abstract methods.
        ServerSocketAppender appender = new ServerSocketAppender();

        // Verify that the setter correctly updates the internal field.
        int expectedSize = 42;
        appender.setClientQueueSize(expectedSize);

        // Use reflection to read the private field 'clientQueueSize'.
        Field clientQueueSizeField = AbstractServerSocketAppender.class
                .getDeclaredField("clientQueueSize");
        clientQueueSizeField.setAccessible(true);
        int actualSize = (int) clientQueueSizeField.get(appender);

        assertEquals("clientQueueSize should be updated by setClientQueueSize()",
                expectedSize, actualSize);
    }
}
