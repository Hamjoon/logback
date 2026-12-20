package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#reset()}.
 */
public class CyclicBufferAppender_reset_6_SBTest {

    @Test
    public void testReset() throws Exception {
        // Create the appender and initialise it
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        // The default max size is sufficient for this test; start the appender to allocate the buffer
        appender.start();

        // Append a dummy event (using a Mockito mock)
        Object mockEvent = Mockito.mock(Object.class);
        appender.append(mockEvent);

        // Access the private CyclicBuffer field via reflection
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> cb = (CyclicBuffer<Object>) cbField.get(appender);

        // Verify that the buffer contains the event we just added
        assertEquals("Buffer should contain one element before reset", 1, cb.length());

        // Call reset()
        appender.reset();

        // After reset the buffer must be empty
        assertEquals("Buffer should be empty after reset", 0, cb.length());
    }
}
