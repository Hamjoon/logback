package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CyclicBufferAppender_stop_2_STest {

    /**
     * Helper that extracts the current length of the {@link CyclicBuffer} held inside the
     * {@link CyclicBufferAppender}.  The implementation works with both older and newer
     * Logback versions by trying the possible method names via reflection.
     */
    private int getBufferLength(CyclicBufferAppender<?> appender) throws Exception {
        // Access the (usually) private field named "cyclicBuffer"
        Field bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(appender);
        assertNotNull("CyclicBuffer field should be non‑null after start()", bufferObj);

        // Try the two method names that have existed in different Logback releases
        Method lengthMethod;
        try {
            lengthMethod = bufferObj.getClass().getMethod("getLength");
        } catch (NoSuchMethodException e) {
            // fallback to the older name
            lengthMethod = bufferObj.getClass().getMethod("length");
        }
        lengthMethod.setAccessible(true);
        return (Integer) lengthMethod.invoke(bufferObj);
    }

    @Test
    public void testStop() throws Exception {
        // Create a CyclicBufferAppender for generic Object events
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Start the appender so that the internal CyclicBuffer is created
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Append a couple of dummy events
        appender.append("event1");
        appender.append("event2");

        // Verify that the internal buffer contains the events
        int lengthBeforeStop = getBufferLength(appender);
        assertEquals("Buffer should contain 2 events before stop()", 2, lengthBeforeStop);

        // Invoke stop()
        appender.stop();

        // After stop the appender must be marked as stopped
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // The buffer should be cleared
        int lengthAfterStop = getBufferLength(appender);
        assertEquals("Buffer should be empty after stop()", 0, lengthAfterStop);
    }
}
