package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for the protected {@code buildComponent(String)} method of
 * {@link CyclicBufferTracker}.
 *
 * The method is protected, therefore a concrete subclass is created inside the
 * test to expose it as a public method.
 */
public class CyclicBufferTracker_buildComponent_4_STest {

    /**
     * Simple concrete subclass that makes {@code buildComponent} public.
     *
     * @param <E> the type of elements stored in the buffer
     */
    private static class ExposedTracker<E> extends CyclicBufferTracker<E> {
        /** expose the protected method */
        public CyclicBuffer<E> exposeBuildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    @Test
    public void testBuildComponent() throws Exception {
        // Arrange: create a tracker and configure a custom max size via reflection
        ExposedTracker<String> tracker = new ExposedTracker<>();
        int expectedSize = 7;

        // The current Logback version does not expose a public setter for maxSize,
        // so we set the private field directly.
        Field maxSizeField = CyclicBufferTracker.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        maxSizeField.setInt(tracker, expectedSize);

        // Act: build a component for a given key
        CyclicBuffer<String> buffer = tracker.exposeBuildComponent("myKey");

        // Assert: the buffer is created and respects the configured max size
        assertNotNull("buildComponent should return a non‑null CyclicBuffer", buffer);
        assertThat("CyclicBuffer should have the size set via reflection",
                buffer.getMaxSize(), Matchers.is(expectedSize));

        // Act again with a different key to ensure a fresh buffer is created each time
        CyclicBuffer<String> anotherBuffer = tracker.exposeBuildComponent("otherKey");
        assertNotNull("Second call should also return a non‑null CyclicBuffer", anotherBuffer);
        assertThat("Second buffer must have the same configured max size",
                anotherBuffer.getMaxSize(), Matchers.is(expectedSize));

        // The two buffers must be distinct instances
        assertNotSame("Buffers for different keys must be distinct objects", buffer, anotherBuffer);
    }
}
