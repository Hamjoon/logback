package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CyclicBufferAppender#getMaxSize()}.
 */
public class CyclicBufferAppender_getMaxSize_7_SDTest {

    @Test
    public void testGetMaxSize() {
        // Create a CyclicBufferAppender with a raw type to avoid dealing with the concrete event type.
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Verify the default max size is a positive value (Logback defaults to 128).
        int defaultSize = appender.getMaxSize();
        assertThat("Default max size should be greater than 0", defaultSize, Matchers.greaterThan(0));

        // Change the max size and verify that the getter reflects the new value.
        int newSize = 10;
        appender.setMaxSize(newSize);
        assertEquals("Getter should return the size set via setMaxSize()", newSize, appender.getMaxSize());
    }
}
