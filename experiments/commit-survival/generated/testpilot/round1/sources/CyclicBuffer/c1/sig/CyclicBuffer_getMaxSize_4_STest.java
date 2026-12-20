package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CyclicBuffer#getMaxSize()}.
 */
public class CyclicBuffer_getMaxSize_4_STest {

    @Test
    public void testGetMaxSize() {
        // Arrange: create a buffer with a known maximum size
        final int expectedSize = 10;
        CyclicBuffer<String> buffer = new CyclicBuffer<>(expectedSize);

        // Act & Assert: the reported max size must match the constructor argument
        assertThat(buffer.getMaxSize(), Matchers.is(expectedSize));

        // Add more elements than the buffer can hold to ensure the max size does not change
        for (int i = 0; i < expectedSize + 5; i++) {
            buffer.add("msg-" + i);
        }

        // The max size should remain unchanged after overflow handling
        assertThat(buffer.getMaxSize(), Matchers.is(expectedSize));
    }
}
