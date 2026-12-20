package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#reset()}.
 */
public class CyclicBufferAppender_reset_6_SBTest {

    @Test
    public void testReset() throws Exception {
        // Create the appender and configure a small buffer size
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3);          // buffer can hold up to 3 events
        appender.start();                // initialise internal CyclicBuffer

        // Append a couple of dummy events
        appender.doAppend(new Object());
        appender.doAppend(new Object());

        // Verify that the buffer contains the events we added
        int lengthBeforeReset = getCyclicBufferLength(appender);
        assertEquals("Buffer should contain 2 events before reset", 2, lengthBeforeReset);

        // Call the method under test
        appender.reset();

        // After reset the internal CyclicBuffer must be empty
        int lengthAfterReset = getCyclicBufferLength(appender);
        assertEquals("Buffer should be empty after reset", 0, lengthAfterReset);
    }

    /**
     * Helper that uses reflection to obtain the current length of the internal
     * {@link CyclicBuffer} used by {@link CyclicBufferAppender}.
     */
    private int getCyclicBufferLength(CyclicBufferAppender<?> appender) throws Exception {
        // The field is named "cb" in the source code of CyclicBufferAppender
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<?> cb = (CyclicBuffer<?>) cbField.get(appender);
        // CyclicBuffer provides a length() method that returns the number of stored elements
        return cb.length();
    }
}
