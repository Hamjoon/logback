package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CyclicBufferAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // Create an appender for a concrete type (String)
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Set a known maxSize (e.g., 10) via reflection because the field is protected
        Field maxSizeField = CyclicBufferAppender.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        maxSizeField.setInt(appender, 10);

        // Invoke start()
        appender.start();

        // Verify that the appender reports itself as started
        assertTrue("Appender should be started", appender.isStarted());

        // Retrieve the internal CyclicBuffer instance created by start()
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbInstance = cbField.get(appender);
        assertNotNull("CyclicBuffer should be instantiated", cbInstance);

        // Verify that the CyclicBuffer was created with the same maxSize we set
        Field cbMaxSizeField = cbInstance.getClass().getDeclaredField("maxSize");
        cbMaxSizeField.setAccessible(true);
        int actualMaxSize = cbMaxSizeField.getInt(cbInstance);
        assertEquals("CyclicBuffer maxSize should match the appender's maxSize", 10, actualMaxSize);
    }
}
