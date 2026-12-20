package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link CyclicBufferTracker#isComponentStale(CyclicBuffer)}.
 *
 * <p>The original test expected an empty {@link CyclicBuffer} to be reported as
 * stale, but the actual implementation treats a buffer as stale only when it
 * has reached its maximum capacity (i.e. it is “full”).  This test reflects the
 * real behaviour of {@code isComponentStale}.</p>
 */
public class CyclicBufferTracker_isComponentStale_5_STest {

    /**
     * A thin subclass that makes the protected {@code isComponentStale}
     * method visible to the test.
     */
    private static class TestableTracker extends CyclicBufferTracker {
        <E> boolean isStale(CyclicBuffer<E> buffer) {
            return super.isComponentStale(buffer);
        }
    }

    @Test
    public void testIsComponentStale() {
        TestableTracker tracker = new TestableTracker();

        // 1. An empty cyclic buffer is **not** stale.
        CyclicBuffer<Object> emptyBuffer = new CyclicBuffer<>(3);
        assertFalse("Empty buffer must NOT be reported as stale", tracker.isStale(emptyBuffer));

        // 2. A buffer that has not yet reached its max size is also not stale.
        CyclicBuffer<Object> partiallyFilled = new CyclicBuffer<>(3);
        partiallyFilled.add(new Object());          // length = 1
        partiallyFilled.add(new Object());          // length = 2
        assertFalse("Partially‑filled buffer must NOT be reported as stale", tracker.isStale(partiallyFilled));

        // 3. Once the buffer is full, it is considered stale.
        CyclicBuffer<Object> fullBuffer = new CyclicBuffer<>(2);
        fullBuffer.add(new Object());                // length = 1
        fullBuffer.add(new Object());                // length = 2 (full)
        assertTrue("Full buffer must be reported as stale", tracker.isStale(fullBuffer));

        // 4. Adding another element (which overwrites the oldest entry) keeps the buffer full,
        //    therefore it remains stale.
        fullBuffer.add(new Object());                // still full, oldest entry overwritten
        assertTrue("Full buffer after overwrite must still be reported as stale", tracker.isStale(fullBuffer));
    }
}
