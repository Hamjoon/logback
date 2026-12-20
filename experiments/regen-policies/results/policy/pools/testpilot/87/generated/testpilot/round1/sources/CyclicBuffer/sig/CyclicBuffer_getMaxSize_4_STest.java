package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class CyclicBuffer_getMaxSize_4_STest {

    @Test
    public void testGetMaxSize() {
        // Arrange: create a CyclicBuffer with a known max size
        int expectedSize = 7;
        CyclicBuffer<String> buffer = new CyclicBuffer<>(expectedSize);

        // Act: retrieve the max size via the method under test
        int actualSize = buffer.getMaxSize();

        // Assert: the returned size matches the one supplied at construction
        assertThat(actualSize, equalTo(expectedSize));

        // Additional sanity check: adding elements must not change the max size
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertThat(buffer.getMaxSize(), equalTo(expectedSize));
    }
}
